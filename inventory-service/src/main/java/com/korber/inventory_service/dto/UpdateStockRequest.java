package com.korber.inventory_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdateStockRequest {

    @NotNull
    private Long productId;

    @NotNull
    @Min(1)
    private Integer quantityToDeduct;
}
