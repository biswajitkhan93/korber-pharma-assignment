package com.korber.order_service.saga;

import com.korber.order_service.dto.OrderRequestDTO;
import com.korber.order_service.dto.OrderResponseDTO;

public interface OrderSaga {

    OrderResponseDTO placeOrder(OrderRequestDTO request);
}
