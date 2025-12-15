package com.korber.inventory_service.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.korber.inventory_service.dto.InventoryCheckResponse;
import com.korber.inventory_service.dto.InventoryDTO;
import com.korber.inventory_service.dto.InventoryResponseDTO;
import com.korber.inventory_service.dto.ReleaseStockRequest;
import com.korber.inventory_service.dto.ReserveStockRequest;
import com.korber.inventory_service.dto.UpdateStockRequest;
import com.korber.inventory_service.entity.Inventory;
import com.korber.inventory_service.entity.InventoryReservation;
import com.korber.inventory_service.enums.RESERVATION_STATUS;
import com.korber.inventory_service.exception.InsufficientStockException;
import com.korber.inventory_service.exception.InvalidInventoryRequestException;
import com.korber.inventory_service.exception.InventoryAlreadyExistsException;
import com.korber.inventory_service.exception.InventoryNotFoundException;
import com.korber.inventory_service.factory.InventoryHandlerFactory;
import com.korber.inventory_service.factory.InventoryHandlerType;
import com.korber.inventory_service.repository.InventoryRepository;
import com.korber.inventory_service.repository.InventoryReservationRepository;
import com.korber.inventory_service.service.InventoryService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

	private final InventoryRepository inventoryRepository;

	private final InventoryHandlerFactory factory;

	private final InventoryReservationRepository inventoryReservationRepository;

	@Override
	public Inventory createInventory(InventoryDTO dto) {

		if (dto == null || dto.getProductName() == null || dto.getProductName().isBlank()) {
			throw new InvalidInventoryRequestException("Product name cannot be empty");
		}

		if (dto.getQuantity() < 0) {
			throw new InvalidInventoryRequestException("Quantity cannot be negative");
		}

		// Check if inventory already exists
		inventoryRepository.findByProductNameIgnoreCase(dto.getProductName()).ifPresent(inv -> {
			throw new InventoryAlreadyExistsException("Inventory already exists for product: " + dto.getProductName());
		});

		Inventory inventory = new Inventory();
		inventory.setProductName(dto.getProductName());
		inventory.setQuantity(dto.getQuantity());
		inventory.setExpiryDate(dto.getExpiryDate());

		try {
			return inventoryRepository.save(inventory);
		} catch (Exception e) {
			throw new InvalidInventoryRequestException("Failed to save inventory: " + e.getMessage());
		}
	}

	@Override
	public Inventory updateInventory(Long id, InventoryDTO dto) {

		Inventory existing = inventoryRepository.findById(id)
				.orElseThrow(() -> new InventoryNotFoundException("Inventory not found with id: " + id));

		if (dto.getQuantity() < 0) {
			throw new InvalidInventoryRequestException("Quantity cannot be negative");
		}

		existing.setProductName(dto.getProductName());
		existing.setQuantity(dto.getQuantity());
		existing.setExpiryDate(dto.getExpiryDate());

		try {
			return inventoryRepository.save(existing);
		} catch (Exception e) {
			throw new InvalidInventoryRequestException("Failed to update inventory: " + e.getMessage());
		}
	}

	@Override
	public Inventory getInventoryById(Long id) {
		return inventoryRepository.findById(id)
				.orElseThrow(() -> new InventoryNotFoundException("Inventory not found with id: " + id));
	}

	@Override
	public List<Inventory> getAllInventory() {

		try {
			List<Inventory> list = inventoryRepository.findAll();

			if (list.isEmpty()) {
				throw new InventoryNotFoundException("No inventory records found");
			}

			return list;
		} catch (Exception e) {
			throw new InvalidInventoryRequestException("Failed to fetch inventory: " + e.getMessage());
		}
	}

	@Override
	public void deleteInventory(Long id) {

		Inventory inventory = inventoryRepository.findById(id)
				.orElseThrow(() -> new InventoryNotFoundException("Inventory not found with id: " + id));

		try {
			inventoryRepository.delete(inventory);
		} catch (Exception e) {
			throw new InvalidInventoryRequestException("Failed to delete inventory: " + e.getMessage());
		}
	}

	@Override
	public Inventory reduceQuantity(Long id, int qty) {

		if (qty <= 0) {
			throw new InvalidInventoryRequestException("Quantity to reduce must be greater than 0");
		}

		Inventory inventory = inventoryRepository.findById(id)
				.orElseThrow(() -> new InventoryNotFoundException("Inventory not found with id: " + id));

		if (inventory.getQuantity() < qty) {
			throw new InsufficientStockException("Not enough stock to reduce quantity");
		}

		inventory.setQuantity(inventory.getQuantity() - qty);

		try {
			return inventoryRepository.save(inventory);
		} catch (Exception e) {
			throw new InvalidInventoryRequestException("Failed to update inventory quantity: " + e.getMessage());
		}
	}

	@Override
	public InventoryResponseDTO getInventoryGroupedByProductId(Long productId) {

		return factory.getHandler(InventoryHandlerType.BATCH).handle(productId);

	}

	@Override
	public InventoryCheckResponse checkAvailableQuantity(Long productId) {
		List<Inventory> inventories = inventoryRepository.findByProductId(productId);

		if (inventories.isEmpty()) {
			throw new InventoryNotFoundException("No inventory found for productId: " + productId);
		}

		int totalQuantity = inventories.stream().mapToInt(Inventory::getQuantity).sum();

		Inventory anyBatch = inventories.get(0);

		return InventoryCheckResponse.builder().productId(productId).productName(anyBatch.getProductName())
				.availableQuantity(totalQuantity).build();
	}

	@Override
	@Transactional
	public void updateStock(UpdateStockRequest request) {

		List<Inventory> inventories = inventoryRepository.findByProductIdOrderByExpiryDateAsc(request.getProductId());

		if (inventories.isEmpty()) {
			throw new InventoryNotFoundException("No inventory found for productId " + request.getProductId());
		}

		int availableQuantity = inventories.stream().mapToInt(Inventory::getQuantity).sum();

		if (availableQuantity < request.getQuantityToDeduct()) {
			throw new InsufficientStockException("Insufficient stock. Available: " + availableQuantity);
		}

		int remainingToDeduct = request.getQuantityToDeduct();

		for (Inventory inventory : inventories) {
			if (remainingToDeduct <= 0)
				break;

			int batchQty = inventory.getQuantity();

			if (batchQty <= remainingToDeduct) {
				inventory.setQuantity(0);
				remainingToDeduct -= batchQty;
			} else {
				inventory.setQuantity(batchQty - remainingToDeduct);
				remainingToDeduct = 0;
			}

			inventoryRepository.save(inventory);
		}
	}

	@Transactional
	public void reserve(ReserveStockRequest request) {

		// 1️⃣ Idempotency check
		inventoryReservationRepository.findByOrderId(request.getOrderId()).ifPresent(res -> {
			if (RESERVATION_STATUS.RESERVED.equals(res.getStatus())) {
				return; // already reserved → safe exit
			}
		});

		// 2️⃣ Fetch inventory FIFO
		List<Inventory> inventories = inventoryRepository.findByProductIdOrderByExpiryDateAsc(request.getProductId());

		if (inventories.isEmpty()) {
			throw new InventoryNotFoundException("No inventory for productId " + request.getProductId());
		}

		int available = inventories.stream().mapToInt(Inventory::getQuantity).sum();

		if (available < request.getQuantity()) {
			throw new InsufficientStockException("Insufficient stock. Available: " + available);
		}

		// 3️⃣ Deduct stock FIFO
		int remaining = request.getQuantity();

		for (Inventory inventory : inventories) {
			if (remaining <= 0)
				break;

			int batchQty = inventory.getQuantity();

			if (batchQty <= remaining) {
				inventory.setQuantity(0);
				remaining -= batchQty;
			} else {
				inventory.setQuantity(batchQty - remaining);
				remaining = 0;
			}

			inventoryRepository.save(inventory);
		}

		// 4️⃣ Save reservation
		InventoryReservation reservation = InventoryReservation.builder().orderId(request.getOrderId())
				.productId(request.getProductId()).quantity(request.getQuantity()).status(RESERVATION_STATUS.RESERVED)
				.build();

		inventoryReservationRepository.save(reservation);
	}

	@Transactional
	public void release(ReleaseStockRequest request) {

		InventoryReservation reservation = inventoryReservationRepository.findByOrderId(request.getOrderId())
				.orElseThrow(() -> new InventoryNotFoundException(
						"No reservation found for orderId " + request.getOrderId()));

		if (RESERVATION_STATUS.RELEASED.equals(reservation.getStatus())) {
			return; // idempotent safe exit
		}

		// Add back stock (simple strategy: newest batch)
		Inventory inventory = inventoryRepository.findByProductIdOrderByExpiryDateAsc(request.getProductId()).get(0);

		inventory.setQuantity(inventory.getQuantity() + reservation.getQuantity());

		inventoryRepository.save(inventory);

		reservation.setStatus(RESERVATION_STATUS.RELEASED);
		inventoryReservationRepository.save(reservation);
	}

}
