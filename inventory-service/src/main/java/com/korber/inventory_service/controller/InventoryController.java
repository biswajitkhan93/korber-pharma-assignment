package com.korber.inventory_service.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.korber.inventory_service.dto.InventoryCheckResponse;
import com.korber.inventory_service.dto.InventoryDTO;
import com.korber.inventory_service.dto.InventoryResponseDTO;
import com.korber.inventory_service.dto.ReleaseStockRequest;
import com.korber.inventory_service.dto.ReserveStockRequest;
import com.korber.inventory_service.dto.UpdateStockRequest;
import com.korber.inventory_service.entity.Inventory;
import com.korber.inventory_service.service.InventoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

	private final InventoryService inventoryService;

	public InventoryController(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	// CREATE
	@PostMapping
	public ResponseEntity<Inventory> createInventory(@RequestBody InventoryDTO inventory) {
		Inventory created = inventoryService.createInventory(inventory);
		return ResponseEntity.ok(created);
	}

	// GET ALL
	@GetMapping
	public ResponseEntity<List<Inventory>> getAllInventory() {
		return ResponseEntity.ok(inventoryService.getAllInventory());
	}

	// UPDATE
	@PutMapping("/{id}")
	public ResponseEntity<Inventory> updateInventory(@PathVariable Long id, @RequestBody InventoryDTO inventory) {

		return ResponseEntity.ok(inventoryService.updateInventory(id, inventory));
	}

	// DELETE
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteInventory(@PathVariable Long id) {
		inventoryService.deleteInventory(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{productId}")
	public ResponseEntity<InventoryResponseDTO> getInventoryByProduct(@PathVariable Long productId) {
		InventoryResponseDTO responseDTO = inventoryService.getInventoryGroupedByProductId(productId);
		return ResponseEntity.ok(responseDTO);
	}

	@GetMapping("/check/{productId}")
	public InventoryCheckResponse checkAvailableQuantity(@PathVariable Long productId) {
		return inventoryService.checkAvailableQuantity(productId);
	}
	
	@PostMapping("/reserve")
	public void reserveStock(@RequestBody ReserveStockRequest request) {
	    inventoryService.reserve(request);
	}
	
	@PostMapping("/release")
	public void releaseStock(@RequestBody ReleaseStockRequest request) {
	    inventoryService.release(request);
	}

	@PostMapping("/update-stock")
	public ResponseEntity<Void> updateStock(@Valid @RequestBody UpdateStockRequest request) {
		inventoryService.updateStock(request);
		return ResponseEntity.ok().build();
	}

}
