package com.fabricstore.FabricStore.domain;

public enum OrderStatus {
	PLACED, CONFIRMED, SHIPPED, DELIVERED, CANCELLED;

	public boolean isOpen() {
		return this != DELIVERED && this != CANCELLED;
	}
}
