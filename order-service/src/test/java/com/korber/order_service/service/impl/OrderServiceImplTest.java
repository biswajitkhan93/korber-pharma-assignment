package com.korber.order_service.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderProcessorFactory orderProcessorFactory;

    @Mock
    private OrderProcessor orderProcessor;

    @Mock
    private InventoryClient inventoryClient;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Orders order;

    @BeforeEach
    void setup() {
        order = Orders.builder()
                .orderId(1L)
                .productId(1001L)
                .productName("Laptop")
                .quantity(2)
                .status(ORDER_STATUS.PLACED)
                .orderDate(LocalDate.now())
                .build();
    }

    // ---------------- CREATE ORDER (Factory) ----------------

    @Test
    void createOrder_success() {

        CreateOrderRequest request = CreateOrderRequest.builder()
                .orderType("STANDARD")
                .productId(1001L)
                .quantity(2)
                .build();

        OrderResponseDTO response = OrderResponseDTO.builder()
                .orderId(1L)
                .productId(1001L)
                .productName("Laptop")
                .quantity(2)
                .status("PLACED")
                .orderDate(LocalDate.now())
                .build();

        when(orderProcessorFactory.getProcessor("STANDARD")).thenReturn(orderProcessor);
        when(orderProcessor.processOrder(request)).thenReturn(response);

        OrderResponseDTO result = orderService.createOrder(request);

        assertNotNull(result);
        assertEquals(1L, result.getOrderId());
        verify(orderProcessorFactory).getProcessor("STANDARD");
    }

    // ---------------- GET ORDER ----------------

    @Test
    void getOrder_success() {

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderResponseDTO response = orderService.getOrder(1L);

        assertEquals(1L, response.getOrderId());
        assertEquals("Laptop", response.getProductName());
    }

    @Test
    void getOrder_notFound() {

        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class,
                () -> orderService.getOrder(1L));
    }

    // ---------------- GET ALL ORDERS ----------------

    @Test
    void getAllOrders_success() {

        when(orderRepository.findAll()).thenReturn(List.of(order));

        List<OrderResponseDTO> result = orderService.getAllOrders();

        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getProductName());
    }

    // ---------------- PLACE ORDER ----------------

    @Test
    void placeOrder_success() {

        OrderRequestDTO request = OrderRequestDTO.builder()
                .productId(1001L)
                .quantity(2)
                .build();

        InventoryCheckResponse inventory = InventoryCheckResponse.builder()
                .productId(1001L)
                .productName("Laptop")
                .availableQuantity(10)
                .build();

        when(inventoryClient.checkAvailability(1001L)).thenReturn(inventory);
        when(orderRepository.save(any(Orders.class))).thenReturn(order);

        OrderResponseDTO response = orderService.placeOrder(request);

        assertNotNull(response);
        assertEquals("PLACED", response.getStatus());

        verify(inventoryClient).updateStock(1001L, 2);
        verify(orderRepository).save(any(Orders.class));
    }

    @Test
    void placeOrder_inventoryServiceDown() {

        OrderRequestDTO request = OrderRequestDTO.builder()
                .productId(1001L)
                .quantity(2)
                .build();

        when(inventoryClient.checkAvailability(1001L)).thenReturn(null);

        assertThrows(UnsuccessfulOrderException.class,
                () -> orderService.placeOrder(request));
    }

    @Test
    void placeOrder_insufficientStock() {

        OrderRequestDTO request = OrderRequestDTO.builder()
                .productId(1001L)
                .quantity(5)
                .build();

        InventoryCheckResponse inventory = InventoryCheckResponse.builder()
                .productId(1001L)
                .productName("Laptop")
                .availableQuantity(2)
                .build();

        when(inventoryClient.checkAvailability(1001L)).thenReturn(inventory);

        assertThrows(UnsuccessfulOrderException.class,
                () -> orderService.placeOrder(request));

        verify(inventoryClient, never()).updateStock(anyLong(), anyInt());
    }
}
