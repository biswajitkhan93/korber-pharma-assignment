package com.korber.inventory_service.factory.impl;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.korber.inventory_service.dto.BatchDTO;
import com.korber.inventory_service.dto.InventoryResponseDTO;
import com.korber.inventory_service.entity.Inventory;
import com.korber.inventory_service.exception.InventoryNotFoundException;
import com.korber.inventory_service.factory.InventoryHandler;
import com.korber.inventory_service.repository.InventoryRepository;

import lombok.RequiredArgsConstructor;

@Component("batchInventoryHandler")
@RequiredArgsConstructor
public class BatchInventoryHandler implements InventoryHandler {

    private final InventoryRepository inventoryRepository;

    @Override
    public InventoryResponseDTO handle(Long productId) {

        List<Inventory> list = inventoryRepository.findByProductId(productId);

        if (list.isEmpty()) {
            throw new InventoryNotFoundException("No inventory found for product: " + productId);
        }

        String name = list.get(0).getProductName();

        List<BatchDTO> batches = list.stream()
                .map(i -> BatchDTO.builder()
                        .batchId(i.getBatchId())
                        .quantity(i.getQuantity())
                        .expiryDate(i.getExpiryDate())
                        .build())
                .sorted(Comparator.comparing(BatchDTO::getExpiryDate))
                .toList();

        return InventoryResponseDTO.builder()
                .productId(productId)
                .productName(name)
                .batches(batches)
                .build();
    }
}
