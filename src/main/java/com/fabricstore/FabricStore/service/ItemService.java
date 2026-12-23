package com.fabricstore.FabricStore.service;

import com.fabricstore.FabricStore.domain.Item;
import com.fabricstore.FabricStore.repo.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ItemService {

	private final ItemRepository items;
	private final NotificationService notifications;

	public ItemService(ItemRepository items, NotificationService notifications) {
		this.items = items;
		this.notifications = notifications;
	}

	public List<Item> list(String q) {
		return (q == null || q.isBlank()) ? items.findByActiveTrueOrderByNameAsc() : items.search(q.trim());
	}

	public Item get(Long id) {
		return items.findById(id).orElseThrow(() -> new BusinessException("Item not found"));
	}

	@Transactional
	public Item save(Item item) {
		item.setSku(item.getSku().trim().toUpperCase());
		items.findBySkuIgnoreCase(item.getSku()).ifPresent(existing -> {
			if (!existing.getId().equals(item.getId())) {
				throw new BusinessException("SKU " + item.getSku() + " is already used by " + existing.getName());
			}
		});
		if (item.getId() != null) {
			Item existing = get(item.getId());
			item.setCreatedAt(existing.getCreatedAt());
		}
		Item saved = items.save(item);
		notifications.checkLowStock(saved);
		return saved;
	}

	/** Adds (or with a negative number removes) stock, for example when a new consignment arrives. */
	@Transactional
	public Item adjustStock(Long id, BigDecimal change) {
		Item item = get(id);
		BigDecimal updated = item.getStock().add(change);
		if (updated.signum() < 0) {
			throw new BusinessException("Stock cannot go below zero");
		}
		item.setStock(updated);
		notifications.checkLowStock(item);
		return item;
	}

	/** Hides an item instead of deleting it, so old bills keep their link. */
	@Transactional
	public void deactivate(Long id) {
		get(id).setActive(false);
	}

	public List<Item> lowStock() {
		return items.findLowStock();
	}

	public List<String> categories() {
		return items.findCategories();
	}
}
