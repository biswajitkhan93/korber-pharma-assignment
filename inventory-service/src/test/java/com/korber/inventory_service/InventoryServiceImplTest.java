package com.korber.inventory_service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.korber.inventory_service.dto.ReserveStockRequest;
import com.korber.inventory_service.entity.Inventory;
import com.korber.inventory_service.exception.InventoryNotFoundException;
import com.korber.inventory_service.repository.InventoryRepository;
import com.korber.inventory_service.repository.InventoryReservationRepository;
import com.korber.inventory_service.service.impl.InventoryServiceImpl;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

	@Mock
	private InventoryRepository inventoryRepository;

	@Mock
	private InventoryReservationRepository reservationRepository;

	@InjectMocks
	private InventoryServiceImpl inventoryService;

	@Test
	void reserveStock_insufficientStock() {

		ReserveStockRequest request = ReserveStockRequest.builder().orderId(1L).productId(1001L).quantity(10).build();

		assertThrows(InventoryNotFoundException.class, () -> inventoryService.reserve(request));

		verify(reservationRepository, never()).save(any());
	}
}
