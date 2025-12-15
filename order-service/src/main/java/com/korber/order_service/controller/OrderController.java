package com.korber.order_service.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.korber.order_service.dto.OrderRequestDTO;
import com.korber.order_service.dto.OrderResponseDTO;
import com.korber.order_service.saga.factory.OrderSagaFactory;
import com.korber.order_service.service.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	private final OrderSagaFactory sagaFactory;

	@PostMapping
	public ResponseEntity<OrderResponseDTO> placeOrder(@RequestBody OrderRequestDTO orderRequest) {
		return ResponseEntity.ok(sagaFactory.getSaga().placeOrder(orderRequest));

	}

	@GetMapping("/{orderId}")
	public ResponseEntity<OrderResponseDTO> getOrder(@PathVariable Long orderId) {
		return ResponseEntity.ok(orderService.getOrder(orderId));
	}

	@GetMapping
	public ResponseEntity<List<OrderResponseDTO>> getAllOrders() {
		return ResponseEntity.ok(orderService.getAllOrders());
	}

}
