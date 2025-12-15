package com.korber.order_service.exception;

public class OrderNotFoundException extends RuntimeException {
	private static final long serialVersionUID = -591410386607602273L;

	public OrderNotFoundException(Long orderId) {
		super("Order not found with ID: " + orderId);
	}
}
