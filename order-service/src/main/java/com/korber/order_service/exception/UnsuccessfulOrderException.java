package com.korber.order_service.exception;

public class UnsuccessfulOrderException extends RuntimeException {

	private static final long serialVersionUID = 1029989981565685438L;

	public UnsuccessfulOrderException(String message) {
		super(message);
	}

	public UnsuccessfulOrderException(String string, Exception ex) {
		super(string, ex);
	}
}
