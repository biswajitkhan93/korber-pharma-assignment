package com.korber.order_service.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.korber.order_service.dto.OrderRequestDTO;
import com.korber.order_service.dto.OrderResponseDTO;
import com.korber.order_service.enums.ORDER_STATUS;
import com.korber.order_service.saga.OrderSaga;
import com.korber.order_service.saga.factory.OrderSagaFactory;
import com.korber.order_service.service.OrderService;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockBean
	private OrderService orderService;

	@MockBean
	private OrderSagaFactory sagaFactory;

	@MockBean
	private OrderSaga orderSaga;

	// ---------------- PLACE ORDER ----------------

	@Test
	void placeOrder_success() throws Exception {

		OrderRequestDTO request = OrderRequestDTO.builder().productId(1001L).quantity(5).build();

		OrderResponseDTO response = OrderResponseDTO.builder().orderId(1L).productId(1001L).productName("Laptop")
				.quantity(5).status(ORDER_STATUS.CONFIRMED.name()).orderDate(LocalDate.now()).build();

		// sagaFactory -> saga -> response
		when(sagaFactory.getSaga()).thenReturn(orderSaga);
		when(orderSaga.placeOrder(any(OrderRequestDTO.class))).thenReturn(response);

		mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
				.andExpect(jsonPath("$.orderId").value(1)).andExpect(jsonPath("$.productId").value(1001))
				.andExpect(jsonPath("$.productName").value("Laptop")).andExpect(jsonPath("$.quantity").value(5))
				.andExpect(jsonPath("$.status").value("CONFIRMED"));
	}

	// ---------------- GET ORDER BY ID ----------------

	@Test
	void getOrder_success() throws Exception {

		OrderResponseDTO response = OrderResponseDTO.builder().orderId(1L).productId(1001L).productName("Laptop")
				.quantity(2).status(ORDER_STATUS.CONFIRMED.name()).orderDate(LocalDate.now()).build();

		when(orderService.getOrder(1L)).thenReturn(response);

		mockMvc.perform(get("/api/orders/{orderId}", 1L)).andExpect(status().isOk())
				.andExpect(jsonPath("$.orderId").value(1)).andExpect(jsonPath("$.productName").value("Laptop"))
				.andExpect(jsonPath("$.quantity").value(2)).andExpect(jsonPath("$.status").value("CONFIRMED"));
	}

	// ---------------- GET ALL ORDERS ----------------

	@Test
	void getAllOrders_success() throws Exception {

		OrderResponseDTO order1 = OrderResponseDTO.builder().orderId(1L).productId(1001L).productName("Laptop")
				.quantity(1).status(ORDER_STATUS.CONFIRMED.name()).orderDate(LocalDate.now()).build();

		OrderResponseDTO order2 = OrderResponseDTO.builder().orderId(2L).productId(1002L).productName("Mobile")
				.quantity(3).status(ORDER_STATUS.DELIVERED.name()).orderDate(LocalDate.now()).build();

		when(orderService.getAllOrders()).thenReturn(List.of(order1, order2));

		mockMvc.perform(get("/api/orders")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].productName").value("Laptop"))
				.andExpect(jsonPath("$[1].productName").value("Mobile"));
	}
}
