package com.korber.inventory_service.factory;

import com.korber.inventory_service.dto.InventoryResponseDTO;

public interface InventoryHandler {

    InventoryResponseDTO handle(Long productId);
}
