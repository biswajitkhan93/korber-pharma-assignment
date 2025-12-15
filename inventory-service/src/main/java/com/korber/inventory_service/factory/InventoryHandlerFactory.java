package com.korber.inventory_service.factory;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.korber.inventory_service.exception.InvalidInventoryRequestException;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InventoryHandlerFactory {

	private final Map<String, InventoryHandler> handlers;

	public InventoryHandler getHandler(InventoryHandlerType type) {

		String key = switch (type) {
		case BATCH -> "batchInventoryHandler";
		case EXPIRY -> "expiryInventoryHandler";
		case WAREHOUSE -> "warehouseInventoryHandler";
		};

		InventoryHandler handler = handlers.get(key);

		if (handler == null) {
			throw new InvalidInventoryRequestException("No handler found for type: " + type);
		}

		return handler;
	}
}
