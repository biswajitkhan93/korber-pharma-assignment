package com.korber.order_service.factory;

import com.korber.order_service.factory.impl.StandardOrderProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderProcessorFactory {

    private final StandardOrderProcessor standardOrderProcessor;

    // Add more processors here in the future

    public OrderProcessor getProcessor(String orderType) {
        switch (orderType.toUpperCase()) {
            case "STANDARD":
                return standardOrderProcessor;
            default:
                throw new IllegalArgumentException("Unknown order type: " + orderType);
        }
    }
}
