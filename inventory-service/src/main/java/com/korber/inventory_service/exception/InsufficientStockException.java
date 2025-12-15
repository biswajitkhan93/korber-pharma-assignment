package com.korber.inventory_service.exception;

public class InsufficientStockException extends RuntimeException {
	private static final long serialVersionUID = -2488227011466674668L;

	public InsufficientStockException(String message) {
		super(message);
	}
}
