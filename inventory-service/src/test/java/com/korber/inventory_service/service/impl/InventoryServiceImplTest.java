package com.korber.inventory_service.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.korber.inventory_service.dto.InventoryCheckResponse;
import com.korber.inventory_service.dto.InventoryDTO;
import com.korber.inventory_service.dto.InventoryResponseDTO;
import com.korber.inventory_service.dto.ReleaseStockRequest;
import com.korber.inventory_service.dto.ReserveStockRequest;
import com.korber.inventory_service.entity.Inventory;
import com.korber.inventory_service.entity.InventoryReservation;
import com.korber.inventory_service.enums.RESERVATION_STATUS;
import com.korber.inventory_service.exception.InsufficientStockException;
import com.korber.inventory_service.exception.InvalidInventoryRequestException;
import com.korber.inventory_service.exception.InventoryAlreadyExistsException;
import com.korber.inventory_service.factory.InventoryHandler;
import com.korber.inventory_service.factory.InventoryHandlerFactory;
import com.korber.inventory_service.factory.InventoryHandlerType;
import com.korber.inventory_service.repository.InventoryRepository;
import com.korber.inventory_service.repository.InventoryReservationRepository;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

	@Mock
	private InventoryRepository inventoryRepository;

	@Mock
	private InventoryReservationRepository inventoryReservationRepository;

	@Mock
	private InventoryHandlerFactory inventoryHandlerFactory;

	@Mock
	private InventoryHandler inventoryHandler;

	@InjectMocks
	private InventoryServiceImpl inventoryService;

	// ---------------- CREATE INVENTORY ----------------

	@Test
	void createInventory_success() {

		InventoryDTO dto = InventoryDTO.builder().productName("Laptop").quantity(10)
				.expiryDate(LocalDate.now().plusDays(30)).build();

		when(inventoryRepository.findByProductNameIgnoreCase("Laptop")).thenReturn(Optional.empty());

		when(inventoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		Inventory result = inventoryService.createInventory(dto);

		assertEquals("Laptop", result.getProductName());
		assertEquals(10, result.getQuantity());
	}

	@Test
	void createInventory_duplicate_shouldThrowException() {

		InventoryDTO dto = InventoryDTO.builder().productName("Laptop").quantity(10).build();

		when(inventoryRepository.findByProductNameIgnoreCase("Laptop"))
				.thenReturn(Optional.of(List.of(new Inventory())));

		assertThrows(InventoryAlreadyExistsException.class, () -> inventoryService.createInventory(dto));
	}

	// ---------------- UPDATE INVENTORY ----------------

	@Test
	void updateInventory_success() {

		Inventory existing = Inventory.builder().id(1L).productName("Old").quantity(5).build();

		InventoryDTO dto = InventoryDTO.builder().productName("New").quantity(20).build();

		when(inventoryRepository.findById(1L)).thenReturn(Optional.of(existing));

		when(inventoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		Inventory updated = inventoryService.updateInventory(1L, dto);

		assertEquals("New", updated.getProductName());
		assertEquals(20, updated.getQuantity());
	}

	// ---------------- GET ALL INVENTORY ----------------

	@Test
	void getAllInventory_success() {

		when(inventoryRepository.findAll()).thenReturn(List.of(new Inventory()));

		List<Inventory> result = inventoryService.getAllInventory();

		assertFalse(result.isEmpty());
	}

	@Test
	void getAllInventory_empty_shouldThrowException() {

		when(inventoryRepository.findAll()).thenReturn(List.of());

		assertThrows(InvalidInventoryRequestException.class, () -> inventoryService.getAllInventory());
	}

	// ---------------- REDUCE QUANTITY ----------------

	@Test
	void reduceQuantity_success() {

		Inventory inventory = Inventory.builder().id(1L).quantity(20).build();

		when(inventoryRepository.findById(1L)).thenReturn(Optional.of(inventory));

		when(inventoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		Inventory result = inventoryService.reduceQuantity(1L, 5);

		assertEquals(15, result.getQuantity());
	}

	@Test
	void reduceQuantity_insufficientStock_shouldThrowException() {

		Inventory inventory = Inventory.builder().quantity(3).build();

		when(inventoryRepository.findById(1L)).thenReturn(Optional.of(inventory));

		assertThrows(InsufficientStockException.class, () -> inventoryService.reduceQuantity(1L, 10));
	}

	// ---------------- CHECK AVAILABLE QUANTITY ----------------

	@Test
	void checkAvailableQuantity_success() {

		Inventory inv1 = Inventory.builder().productId(1001L).productName("Laptop").quantity(10).build();

		Inventory inv2 = Inventory.builder().productId(1001L).productName("Laptop").quantity(20).build();

		when(inventoryRepository.findByProductId(1001L)).thenReturn(List.of(inv1, inv2));

		InventoryCheckResponse response = inventoryService.checkAvailableQuantity(1001L);

		assertEquals(30, response.getAvailableQuantity());
	}

	// ---------------- GROUPED INVENTORY ----------------

	@Test
	void getInventoryGroupedByProductId_success() {

		InventoryResponseDTO dto = InventoryResponseDTO.builder().productId(1001L).productName("Laptop").build();

		when(inventoryHandlerFactory.getHandler(InventoryHandlerType.BATCH)).thenReturn(inventoryHandler);

		when(inventoryHandler.handle(1001L)).thenReturn(dto);

		InventoryResponseDTO result = inventoryService.getInventoryGroupedByProductId(1001L);

		assertEquals("Laptop", result.getProductName());
	}

	// ---------------- RESERVE STOCK ----------------

	@Test
	void reserveStock_success() {

		ReserveStockRequest request = ReserveStockRequest.builder().orderId(1L).productId(1001L).quantity(5).build();

		Inventory inventory = Inventory.builder().quantity(10).build();

		when(inventoryReservationRepository.findByOrderId(1L)).thenReturn(Optional.empty());

		when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(1001L)).thenReturn(List.of(inventory));

		inventoryService.reserve(request);

		verify(inventoryRepository).save(any(Inventory.class));
		verify(inventoryReservationRepository).save(any(InventoryReservation.class));
	}

	// ---------------- RELEASE STOCK ----------------

	@Test
	void releaseStock_success() {

		InventoryReservation reservation = InventoryReservation.builder().orderId(1L).productId(1001L).quantity(5)
				.status(RESERVATION_STATUS.RESERVED).build();

		Inventory inventory = Inventory.builder().quantity(10).build();

		when(inventoryReservationRepository.findByOrderId(1L)).thenReturn(Optional.of(reservation));

		when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(1001L)).thenReturn(List.of(inventory));

		inventoryService.release(ReleaseStockRequest.builder().orderId(1L).productId(1001L).build());

		assertEquals(RESERVATION_STATUS.RELEASED, reservation.getStatus());
		verify(inventoryRepository).save(any());
	}
}
