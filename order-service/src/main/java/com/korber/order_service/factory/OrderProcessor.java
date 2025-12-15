package com.korber.order_service.factory;

import com.korber.order_service.dto.CreateOrderRequest;
import com.korber.order_service.dto.OrderResponseDTO;

public interface OrderProcessor {
    OrderResponseDTO processOrder(CreateOrderRequest request);
}
