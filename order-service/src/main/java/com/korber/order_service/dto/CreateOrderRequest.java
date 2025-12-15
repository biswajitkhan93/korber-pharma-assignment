package com.korber.order_service.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequest {
	private Long productId;
	private String productName;
	private Integer quantity;
	private String orderType; // e.g., STANDARD, PRIORITY
}
