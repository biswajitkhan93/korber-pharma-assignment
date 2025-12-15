package com.korber.inventory_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryDTO {

	private Integer batchId;

	private Long productId;

	private String productName;

	private Integer quantity;

	private LocalDate expiryDate;
}
