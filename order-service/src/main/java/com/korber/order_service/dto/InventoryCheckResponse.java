package com.korber.order_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryCheckResponse {

    private Long productId;

    private String productName;

    /**
     * Total available quantity across all batches
     */
    private Integer availableQuantity;
}
