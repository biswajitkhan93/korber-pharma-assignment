package com.korber.order_service.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.korber.order_service.client.InventoryClient;
import com.korber.order_service.dto.CreateOrderRequest;
import com.korber.order_service.dto.InventoryCheckResponse;
import com.korber.order_service.dto.OrderRequestDTO;
import com.korber.order_service.dto.OrderResponseDTO;
import com.korber.order_service.entity.Orders;
import com.korber.order_service.enums.ORDER_STATUS;
import com.korber.order_service.exception.OrderNotFoundException;
import com.korber.order_service.exception.UnsuccessfulOrderException;
import com.korber.order_service.factory.OrderProcessor;
import com.korber.order_service.factory.OrderProcessorFactory;
import com.korber.order_service.repository.OrderRepository;
import com.korber.order_service.service.OrderService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

	private final OrderRepository orderRepository;
	private final OrderProcessorFactory orderProcessorFactory;
	private final InventoryClient inventoryClient;

	@Override
	public OrderResponseDTO createOrder(CreateOrderRequest request) {
		String orderType = request.getOrderType() != null ? request.getOrderType() : "STANDARD";
		OrderProcessor processor = orderProcessorFactory.getProcessor(orderType);
		return processor.processOrder(request);
	}

	@Override
	public OrderResponseDTO getOrder(Long orderId) {
		return orderRepository.findById(orderId).map(this::mapToDTO)
				.orElseThrow(() -> new OrderNotFoundException(orderId));
	}

	@Override
	public List<OrderResponseDTO> getAllOrders() {
		return orderRepository.findAll().stream().map(this::mapToDTO).toList();
	}

	private OrderResponseDTO mapToDTO(Orders order) {
		return OrderResponseDTO.builder().orderId(order.getOrderId()).productId(order.getProductId())
				.productName(order.getProductName()).quantity(order.getQuantity()).status(order.getStatus().toString())
				.orderDate(order.getOrderDate()).build();
	}

	@Override
	public OrderResponseDTO placeOrder(OrderRequestDTO orderRequest) {

		// 1. Check inventory
		InventoryCheckResponse inventory = inventoryClient.checkAvailability(orderRequest.getProductId());

		if (inventory == null) {
			throw new UnsuccessfulOrderException("Inventory service unavailable");
		}

		if (inventory.getAvailableQuantity() < orderRequest.getQuantity()) {
			throw new UnsuccessfulOrderException("Insufficient stock for product " + orderRequest.getProductId());
		}

		// 2. Deduct stock
		inventoryClient.updateStock(orderRequest.getProductId(), orderRequest.getQuantity());

		// 3. Save order
		Orders order = Orders.builder().productId(orderRequest.getProductId()).productName(inventory.getProductName())
				.quantity(orderRequest.getQuantity()).status(ORDER_STATUS.PLACED).orderDate(LocalDate.now()).build();

		orderRepository.save(order);

		return OrderResponseDTO.builder().orderId(order.getOrderId())
				.productId(order.getProductId())
				.productName(order.getProductName())
				.quantity(order.getQuantity())
				.status(order.getStatus().toString())
				.orderDate(order.getOrderDate())
				.build();
	}

}
