package com.fabricstore.FabricStore.service;

import java.math.BigDecimal;

public record LineRequest(Long itemId, BigDecimal quantity) {
}
