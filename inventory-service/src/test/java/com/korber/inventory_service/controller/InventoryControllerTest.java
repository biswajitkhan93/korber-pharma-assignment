package com.korber.inventory_service.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import com.korber.inventory_service.dto.BatchDTO;
import com.korber.inventory_service.dto.InventoryCheckResponse;
import com.korber.inventory_service.dto.InventoryDTO;
import com.korber.inventory_service.dto.InventoryResponseDTO;
import com.korber.inventory_service.dto.ReleaseStockRequest;
import com.korber.inventory_service.dto.ReserveStockRequest;
import com.korber.inventory_service.dto.UpdateStockRequest;
import com.korber.inventory_service.entity.Inventory;
import com.korber.inventory_service.service.InventoryService;

@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private InventoryService inventoryService;

	@Autowired
	private ObjectMapper objectMapper;

	// ---------------- CREATE ----------------
	@Test
	void createInventory_shouldReturn200() throws Exception {

		InventoryDTO dto = InventoryDTO.builder().productId(1001L).productName("Laptop").quantity(50)
				.expiryDate(LocalDate.now().plusDays(30)).build();

		Inventory inventory = Inventory.builder().id(1L).productId(1001L).productName("Laptop").quantity(50)
				.expiryDate(dto.getExpiryDate()).build();

		when(inventoryService.createInventory(any(InventoryDTO.class))).thenReturn(inventory);

		mockMvc.perform(post("/api/inventory").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(dto))).andExpect(status().isOk())
				.andExpect(jsonPath("$.productId").value(1001L)).andExpect(jsonPath("$.productName").value("Laptop"));
	}

	// ---------------- GET ALL ----------------
	@Test
	void getAllInventory_shouldReturnList() throws Exception {

		Inventory inventory = Inventory.builder().id(1L).productId(1001L).productName("Laptop").quantity(50)
				.expiryDate(LocalDate.now().plusDays(30)).build();

		when(inventoryService.getAllInventory()).thenReturn(List.of(inventory));

		mockMvc.perform(get("/api/inventory")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].productId").value(1001L));
	}

	// ---------------- UPDATE ----------------
	@Test
	void updateInventory_shouldReturnUpdated() throws Exception {

		InventoryDTO dto = InventoryDTO.builder().productId(1001L).productName("Laptop Pro").quantity(40)
				.expiryDate(LocalDate.now().plusDays(40)).build();

		Inventory updated = Inventory.builder().id(1L).productId(1001L).productName("Laptop Pro").quantity(40)
				.expiryDate(dto.getExpiryDate()).build();

		when(inventoryService.updateInventory(eq(1L), any(InventoryDTO.class))).thenReturn(updated);

		mockMvc.perform(put("/api/inventory/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(dto))).andExpect(status().isOk())
				.andExpect(jsonPath("$.productName").value("Laptop Pro"));
	}

	// ---------------- DELETE ----------------
	@Test
	void deleteInventory_shouldReturn204() throws Exception {

		doNothing().when(inventoryService).deleteInventory(1L);

		mockMvc.perform(delete("/api/inventory/{id}", 1L)).andExpect(status().isNoContent());
	}

	// ---------------- GET BY PRODUCT ----------------
	@Test
	void getInventoryByProduct_shouldReturnGroupedResponse() throws Exception {

		InventoryResponseDTO response = InventoryResponseDTO.builder().productId(1001L).productName("Laptop")
				.batches(List.of(
						BatchDTO.builder().batchId(1).quantity(20).expiryDate(LocalDate.parse("2025-12-31")).build()))
				.build();

		when(inventoryService.getInventoryGroupedByProductId(1001L)).thenReturn(response);

		mockMvc.perform(get("/api/inventory/{productId}", 1001L)).andExpect(status().isOk())
				.andExpect(jsonPath("$.productName").value("Laptop"))
				.andExpect(jsonPath("$.batches[0].batchId").value(1));
	}

	// ---------------- CHECK AVAILABILITY ----------------
	@Test
	void checkAvailableQuantity_shouldReturnAvailability() throws Exception {

		InventoryCheckResponse response = new InventoryCheckResponse(1001L, "Laptop", 80);

		when(inventoryService.checkAvailableQuantity(1001L)).thenReturn(response);

		mockMvc.perform(get("/api/inventory/check/{productId}", 1001L)).andExpect(status().isOk())
				.andExpect(jsonPath("$.availableQuantity").value(80));
	}

	// ---------------- RESERVE STOCK ----------------
	@Test
	void reserveStock_shouldReturn200() throws Exception {

		ReserveStockRequest request = ReserveStockRequest.builder().orderId(1L).productId(1001L).quantity(10).build();

		doNothing().when(inventoryService).reserve(any());

		mockMvc.perform(post("/api/inventory/reserve").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request))).andExpect(status().isOk());
	}

	// ---------------- RELEASE STOCK ----------------
	@Test
	void releaseStock_shouldReturn200() throws Exception {

		ReleaseStockRequest request = ReleaseStockRequest.builder().orderId(1L).productId(1001L).quantity(10).build();

		doNothing().when(inventoryService).release(any());

		mockMvc.perform(post("/api/inventory/release").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request))).andExpect(status().isOk());
	}

	// ---------------- UPDATE STOCK ----------------
	@Test
	void updateStock_shouldReturn200() throws Exception {

		UpdateStockRequest request = UpdateStockRequest.builder().productId(1001L).quantityToDeduct(20).build();

		doNothing().when(inventoryService).updateStock(any());

		mockMvc.perform(post("/api/inventory/update-stock").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request))).andExpect(status().isOk());
	}
}
