package com.korber.order_service.factory.impl;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.korber.order_service.dto.CreateOrderRequest;
import com.korber.order_service.dto.OrderResponseDTO;
import com.korber.order_service.entity.Orders;
import com.korber.order_service.enums.ORDER_STATUS;
import com.korber.order_service.factory.OrderProcessor;
import com.korber.order_service.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class StandardOrderProcessor implements OrderProcessor {

    private final OrderRepository orderRepository;

    @Override
    public OrderResponseDTO processOrder(CreateOrderRequest request) {
        Orders order = Orders.builder()
                .productId(request.getProductId())
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .status(ORDER_STATUS.PLACED)
                .orderDate(LocalDate.now())
                .build();

        Orders saved = orderRepository.save(order);

        return OrderResponseDTO.builder()
                .orderId(saved.getOrderId())
                .productId(saved.getProductId())
                .productName(saved.getProductName())
                .quantity(saved.getQuantity())
                .status(saved.getStatus().toString())
                .orderDate(saved.getOrderDate())
                .build();
    }
}
