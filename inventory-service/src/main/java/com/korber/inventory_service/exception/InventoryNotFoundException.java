package com.korber.inventory_service.exception;

public class InventoryNotFoundException extends RuntimeException {
	private static final long serialVersionUID = 2732058504834398414L;

	public InventoryNotFoundException(String message) {
		super(message);
	}
}
