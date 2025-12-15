package com.korber.order_service.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponseDTO {
	private Long orderId;
	private Long productId;
	private String productName;
	private Integer quantity;
	private String status;
	private LocalDate orderDate;
}
