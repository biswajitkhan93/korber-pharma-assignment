package com.korber.order_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.korber.order_service.dto.InventoryCheckResponse;
import com.korber.order_service.dto.ReleaseStockRequest;
import com.korber.order_service.dto.ReserveStockRequest;
import com.korber.order_service.dto.UpdateStockRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryClient {

	private final RestTemplate restTemplate;

	@Value("${inventory.service.base-url}")
	private String inventoryBaseUrl;

	// Check availability
	public InventoryCheckResponse checkAvailability(Long productId) {
		String url = inventoryBaseUrl + "/check/" + productId;
		return restTemplate.getForObject(url, InventoryCheckResponse.class);
	}

	// Update stock
	public void updateStock(Long productId, Integer quantityToDeduct) {
		String url = inventoryBaseUrl + "/update-stock";

		UpdateStockRequest request = new UpdateStockRequest();
		request.setProductId(productId);
		request.setQuantityToDeduct(quantityToDeduct);

		restTemplate.postForObject(url, request, Void.class);
	}

	public void reserveStock(ReserveStockRequest request) {
		String url = inventoryBaseUrl + "/reserve1";
		restTemplate.postForEntity(url, request, Void.class);
	}

	public void releaseStock(ReleaseStockRequest request) {
		String url = inventoryBaseUrl + "/release";
		restTemplate.postForEntity(url, request, Void.class);
	}
}
