package com.korber.order_service.saga.factory;

import org.springframework.stereotype.Component;

import com.korber.order_service.saga.OrderSaga;

@Component
public class OrderSagaFactory {

    private final OrderSaga orderPlacementSaga;

    public OrderSagaFactory(OrderSaga orderPlacementSaga) {
        this.orderPlacementSaga = orderPlacementSaga;
    }

    public OrderSaga getSaga() {
        return orderPlacementSaga;
    }
}
