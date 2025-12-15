package com.korber.inventory_service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import com.korber.inventory_service.dto.ReserveStockRequest;
import com.korber.inventory_service.entity.Inventory;
import com.korber.inventory_service.repository.InventoryRepository;
import com.korber.inventory_service.service.InventoryService;

@SpringBootTest
@Transactional
@DirtiesContext
class InventoryIntegrationTest {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private InventoryService inventoryService;

    @Test
    void reserveStock_shouldPersistChanges() {

        Inventory inventory = Inventory.builder()
                .productId(2001L)
                .batchId(1001)
                .productName("Tablet")
                .quantity(100)
                .expiryDate(LocalDate.now().plusDays(60))
                .build();

        inventoryRepository.save(inventory);

        ReserveStockRequest request = ReserveStockRequest.builder()
                .orderId(101L)
                .productId(2001L)
                .quantity(30)
                .build();

        inventoryService.reserve(request);

        List<Inventory> updated =
                Optional.of(inventoryRepository.findByProductId(2001L)).orElseThrow();

        assertEquals(70, updated.get(0).getQuantity());
    }
}
