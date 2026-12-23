package com.fabricstore.FabricStore.domain;

public enum Unit {
	PIECE("pc"), METER("m");

	private final String label;

	Unit(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
