package com.korber.inventory_service.exception;

public class InvalidInventoryRequestException extends RuntimeException {
	private static final long serialVersionUID = 5018225641296782619L;

	public InvalidInventoryRequestException(String message) {
		super(message);
	}
}
