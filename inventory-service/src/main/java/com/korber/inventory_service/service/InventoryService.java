package com.korber.inventory_service.service;

import java.util.List;

import com.korber.inventory_service.dto.InventoryCheckResponse;
import com.korber.inventory_service.dto.InventoryDTO;
import com.korber.inventory_service.dto.InventoryResponseDTO;
import com.korber.inventory_service.dto.ReleaseStockRequest;
import com.korber.inventory_service.dto.ReserveStockRequest;
import com.korber.inventory_service.dto.UpdateStockRequest;
import com.korber.inventory_service.entity.Inventory;

public interface InventoryService {

	Inventory createInventory(InventoryDTO inventory);

	Inventory getInventoryById(Long id);

	List<Inventory> getAllInventory();

	Inventory updateInventory(Long id, InventoryDTO inventory);

	void deleteInventory(Long id);
	
	Inventory reduceQuantity(Long id, int qty);

	InventoryResponseDTO getInventoryGroupedByProductId(Long productId);
	
    InventoryCheckResponse checkAvailableQuantity(Long productId);
    
    void reserve(ReserveStockRequest request);
    
    void release(ReleaseStockRequest request);

    void updateStock(UpdateStockRequest request);

}
