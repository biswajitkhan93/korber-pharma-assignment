package com.korber.inventory_service.exception;

public class InventoryDatabaseException extends RuntimeException {
	private static final long serialVersionUID = -7099333749136331980L;

	public InventoryDatabaseException(String message, Throwable cause) {
		super(message, cause);
	}
}
