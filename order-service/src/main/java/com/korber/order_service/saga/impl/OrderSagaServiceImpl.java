package com.korber.order_service.saga.impl;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.korber.order_service.client.InventoryClient;
import com.korber.order_service.dto.InventoryCheckResponse;
import com.korber.order_service.dto.OrderRequestDTO;
import com.korber.order_service.dto.OrderResponseDTO;
import com.korber.order_service.dto.ReleaseStockRequest;
import com.korber.order_service.dto.ReserveStockRequest;
import com.korber.order_service.entity.Orders;
import com.korber.order_service.enums.ORDER_STATUS;
import com.korber.order_service.exception.UnsuccessfulOrderException;
import com.korber.order_service.repository.OrderRepository;
import com.korber.order_service.saga.OrderSaga;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderSagaServiceImpl implements OrderSaga {

	private final OrderRepository orderRepository;
	private final InventoryClient inventoryClient;

	@Transactional
	public OrderResponseDTO placeOrder(OrderRequestDTO request) {

		// STEP 1. Check inventory
		InventoryCheckResponse inventory = inventoryClient.checkAvailability(request.getProductId());

		if (inventory.getAvailableQuantity() < request.getQuantity()) {
			throw new UnsuccessfulOrderException("Insufficient stock for product " + request.getProductId());
		}

		// STEP 1: Create order as PENDING
		Orders order = Orders.builder().productId(request.getProductId()).productName(inventory.getProductName())
				.quantity(request.getQuantity()).status(ORDER_STATUS.PENDING).orderDate(LocalDate.now()).build();

		order = orderRepository.save(order);

		try {
			// STEP 2: Reserve inventory
			inventoryClient.reserveStock(ReserveStockRequest.builder().orderId(order.getOrderId())
					.productId(order.getProductId()).quantity(order.getQuantity()).build());

			// STEP 3: Confirm order
			order.setStatus(ORDER_STATUS.CONFIRMED);
			orderRepository.save(order);

			return OrderResponseDTO.builder().orderId(order.getOrderId()).productId(order.getProductId())
					.productName(order.getProductName()).quantity(order.getQuantity())
					.status(order.getStatus().toString()).orderDate(order.getOrderDate()).build();

		} catch (Exception ex) {

			// COMPENSATION
			try {
				inventoryClient.releaseStock(ReleaseStockRequest.builder().orderId(order.getOrderId())
						.productId(order.getProductId()).quantity(order.getQuantity()).build());
			} catch (Exception e) {
				order.setStatus(ORDER_STATUS.CANCELLED);
				orderRepository.save(order);
			}

			order.setStatus(ORDER_STATUS.CANCELLED);
			orderRepository.save(order);
			throw new UnsuccessfulOrderException("Order failed, rolled back", ex);
		}
	}
}
