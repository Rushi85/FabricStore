package com.fabricstore.FabricStore.web;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** The online shopper's cart, kept in their browser session: item id -> quantity. */
@Component
@SessionScope
public class ShopCart implements Serializable {

	private final Map<Long, BigDecimal> lines = new LinkedHashMap<>();

	public void add(Long itemId, BigDecimal qty) {
		lines.merge(itemId, qty, BigDecimal::add);
	}

	public void set(Long itemId, BigDecimal qty) {
		if (qty == null || qty.signum() <= 0) {
			lines.remove(itemId);
		}
		else {
			lines.put(itemId, qty);
		}
	}

	public Map<Long, BigDecimal> getLines() {
		return new LinkedHashMap<>(lines);
	}

	public int getSize() {
		return lines.size();
	}

	public void clear() {
		lines.clear();
	}
}
