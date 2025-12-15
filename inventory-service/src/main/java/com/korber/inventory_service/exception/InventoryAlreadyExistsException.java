package com.korber.inventory_service.exception;

public class InventoryAlreadyExistsException extends RuntimeException {
	private static final long serialVersionUID = -2013261827421843829L;

	public InventoryAlreadyExistsException(String message) {
		super(message);
	}
}