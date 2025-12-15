package com.korber.order_service.saga;

import com.korber.order_service.client.InventoryClient;
import com.korber.order_service.dto.InventoryCheckResponse;
import com.korber.order_service.dto.OrderRequestDTO;
import com.korber.order_service.entity.Orders;
import com.korber.order_service.enums.ORDER_STATUS;
import com.korber.order_service.repository.OrderRepository;
import com.korber.order_service.saga.impl.OrderSagaServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderSagaServiceImplTest {

	@Mock
	private OrderRepository orderRepository;

	@Mock
	private InventoryClient inventoryClient;

	@InjectMocks
	private OrderSagaServiceImpl sagaService;

	@Test
	void placeOrder_success() {

		OrderRequestDTO request = OrderRequestDTO.builder().productId(1001L).quantity(5).build();

		InventoryCheckResponse inventoryResponse = new InventoryCheckResponse(1001L, "Laptop", 50);

		when(inventoryClient.checkAvailability(1001L)).thenReturn(inventoryResponse);

		when(orderRepository.save(any(Orders.class))).thenAnswer(invocation -> invocation.getArgument(0));

		var response = sagaService.placeOrder(request);

		assertEquals(ORDER_STATUS.CONFIRMED.toString(), response.getStatus());
		verify(inventoryClient).reserveStock(any());
	}
}
