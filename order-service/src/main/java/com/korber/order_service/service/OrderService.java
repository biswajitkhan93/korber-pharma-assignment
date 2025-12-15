package com.korber.order_service.service;

import com.korber.order_service.dto.CreateOrderRequest;
import com.korber.order_service.dto.OrderRequestDTO;
import com.korber.order_service.dto.OrderResponseDTO;

import java.util.List;

public interface OrderService {
	OrderResponseDTO createOrder(CreateOrderRequest request);

	OrderResponseDTO getOrder(Long orderId);

	List<OrderResponseDTO> getAllOrders();

	OrderResponseDTO placeOrder(OrderRequestDTO orderRequest);
}
