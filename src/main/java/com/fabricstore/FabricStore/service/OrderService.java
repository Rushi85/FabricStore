package com.fabricstore.FabricStore.service;

import com.fabricstore.FabricStore.domain.*;
import com.fabricstore.FabricStore.repo.ItemRepository;
import com.fabricstore.FabricStore.repo.OnlineOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

	private final OnlineOrderRepository orders;
	private final ItemRepository items;
	private final NumberGenerator numbers;
	private final NotificationService notifications;
	private final BillingService billing;
	private final WhatsAppService whatsApp;
	private final MessageTemplates templates;
	private final StoreSettings settings;

	public OrderService(OnlineOrderRepository orders, ItemRepository items, NumberGenerator numbers,
			NotificationService notifications, BillingService billing, WhatsAppService whatsApp,
			MessageTemplates templates, StoreSettings settings) {
		this.orders = orders;
		this.items = items;
		this.numbers = numbers;
		this.notifications = notifications;
		this.billing = billing;
		this.whatsApp = whatsApp;
		this.templates = templates;
		this.settings = settings;
	}

	/** Places a cash-on-delivery order and reserves its stock. */
	@Transactional
	public OnlineOrder place(Map<Long, BigDecimal> cart, String name, String phone, String address, String note) {
		if (cart == null || cart.isEmpty()) {
			throw new BusinessException("Your cart is empty");
		}
		if (isBlank(name) || isBlank(phone) || isBlank(address)) {
			throw new BusinessException("Please fill in your name, phone and delivery address");
		}
		if (phone.replaceAll("[^0-9]", "").length() < 10) {
			throw new BusinessException("Please enter a valid 10-digit phone number");
		}
		OnlineOrder order = new OnlineOrder();
		order.setOrderNumber(numbers.nextOrderNumber());
		order.setCustomerName(name.trim());
		order.setCustomerPhone(phone.trim());
		order.setAddress(address.trim());
		order.setNote(isBlank(note) ? null : note.trim());

		BigDecimal subtotal = BigDecimal.ZERO;
		for (Map.Entry<Long, BigDecimal> e : cart.entrySet()) {
			Item item = items.findById(e.getKey())
					.filter(i -> i.isActive() && i.isOnlineVisible())
					.orElseThrow(() -> new BusinessException("An item in your cart is no longer available"));
			BigDecimal qty = e.getValue();
			if (qty.signum() <= 0) {
				continue;
			}
			if (item.getStock().compareTo(qty) < 0) {
				throw new BusinessException("Sorry, only " + item.getStock().stripTrailingZeros().toPlainString()
						+ " " + item.getUnit().getLabel() + " of " + item.getName() + " is available");
			}
			item.setStock(item.getStock().subtract(qty));
			OrderLine line = new OrderLine();
			line.setItem(item);
			line.setItemName(item.getName());
			line.setUnitPrice(item.getPrice());
			line.setQuantity(qty);
			line.setLineTotal(Money.round(item.getPrice().multiply(qty)));
			order.addLine(line);
			subtotal = subtotal.add(line.getLineTotal());
		}
		if (order.getLines().isEmpty()) {
			throw new BusinessException("Your cart is empty");
		}
		BigDecimal taxPercent = settings.getGstPercent();
		BigDecimal tax = Money.percentOf(subtotal, taxPercent);
		order.setSubtotal(Money.round(subtotal));
		order.setTaxPercent(taxPercent);
		order.setTaxAmount(tax);
		order.setTotal(Money.round(subtotal.add(tax)));
		OnlineOrder saved = orders.save(order);

		notifications.notifyOwner(Notification.Type.NEW_ORDER,
				"New online order " + saved.getOrderNumber() + " from " + saved.getCustomerName()
						+ " for " + Money.format(saved.getTotal()),
				"/orders/" + saved.getId());
		for (OrderLine line : saved.getLines()) {
			notifications.checkLowStock(line.getItem());
		}
		whatsApp.sendLater(saved.getCustomerPhone(), templates.orderPlaced(saved));
		return saved;
	}

	@Transactional
	public OnlineOrder updateStatus(Long id, OrderStatus status, boolean notifyCustomer) {
		OnlineOrder order = get(id);
		if (!order.getStatus().isOpen()) {
			throw new BusinessException("Order " + order.getOrderNumber() + " is already " + order.getStatus());
		}
		if (status == order.getStatus()) {
			return order;
		}
		if (status == OrderStatus.CANCELLED) {
			for (OrderLine line : order.getLines()) {
				if (line.getItem() != null) {
					line.getItem().setStock(line.getItem().getStock().add(line.getQuantity()));
				}
			}
		}
		order.setStatus(status);
		order.setUpdatedAt(LocalDateTime.now());
		if (status == OrderStatus.DELIVERED) {
			Bill bill = billing.createOnlineBill(order);
			order.setBillId(bill.getId());
		}
		if (notifyCustomer) {
			whatsApp.sendLater(order.getCustomerPhone(), templates.orderStatus(order));
		}
		return order;
	}

	public OnlineOrder get(Long id) {
		return orders.findById(id).orElseThrow(() -> new BusinessException("Order not found"));
	}

	public OnlineOrder getByNumber(String number) {
		return orders.findByOrderNumber(number).orElseThrow(() -> new BusinessException("Order not found"));
	}

	public List<OnlineOrder> list(OrderStatus status) {
		return status == null ? orders.findAllByOrderByCreatedAtDesc() : orders.findByStatusOrderByCreatedAtDesc(status);
	}

	public long openCount() {
		return orders.countByStatusIn(EnumSet.of(OrderStatus.PLACED, OrderStatus.CONFIRMED, OrderStatus.SHIPPED));
	}

	private static boolean isBlank(String s) {
		return s == null || s.isBlank();
	}
}
