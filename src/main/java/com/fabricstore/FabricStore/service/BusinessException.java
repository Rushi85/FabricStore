package com.fabricstore.FabricStore.service;

/** A problem the user can fix, such as not enough stock; shown on the page. */
public class BusinessException extends RuntimeException {

	public BusinessException(String message) {
		super(message);
	}
}
