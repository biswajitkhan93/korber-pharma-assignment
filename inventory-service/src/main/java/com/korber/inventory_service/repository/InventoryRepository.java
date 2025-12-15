package com.korber.inventory_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.korber.inventory_service.entity.Inventory;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

	// Find by productId
	List<Inventory> findByProductId(Long productId);

	// Find by batchId
	List<Inventory> findByBatchId(Integer batchId);

	// Find by product name
	Optional<List<Inventory>> findByProductNameIgnoreCase(String productName);

	// Find items that are expired
	List<Inventory> findByExpiryDateBefore(java.time.LocalDate date);

	// Custom: Find item by productId and batchId
	Inventory findByProductIdAndBatchId(Long productId, Integer batchId);
	
	List<Inventory> findByProductIdOrderByExpiryDateAsc(Long productId);
}