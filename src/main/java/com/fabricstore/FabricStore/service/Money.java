package com.fabricstore.FabricStore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {

	private static final BigDecimal HUNDRED = new BigDecimal("100");

	private Money() {
	}

	public static BigDecimal round(BigDecimal value) {
		return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
	}

	public static BigDecimal percentOf(BigDecimal amount, BigDecimal percent) {
		return round(amount.multiply(percent).divide(HUNDRED, 4, RoundingMode.HALF_UP));
	}

	public static String format(BigDecimal value) {
		return "Rs." + round(value).toPlainString();
	}
}
