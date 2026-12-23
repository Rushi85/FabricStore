package com.fabricstore.FabricStore.service;

import com.fabricstore.FabricStore.domain.*;
import com.fabricstore.FabricStore.repo.BillRepository;
import com.fabricstore.FabricStore.repo.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class BillingService {

	private final BillRepository bills;
	private final ItemRepository items;
	private final NumberGenerator numbers;
	private final NotificationService notifications;

	public BillingService(BillRepository bills, ItemRepository items, NumberGenerator numbers,
			NotificationService notifications) {
		this.bills = bills;
		this.items = items;
		this.numbers = numbers;
		this.notifications = notifications;
	}

	/** Creates a counter bill and takes the sold quantities out of stock. */
	@Transactional
	public Bill createStoreBill(String customerName, String customerPhone, List<LineRequest> requested,
			BigDecimal discount, BigDecimal taxPercent, PaymentMode paymentMode, String username) {
		Map<Long, BigDecimal> merged = merge(requested);
		if (merged.isEmpty()) {
			throw new BusinessException("Add at least one item to the bill");
		}
		Bill bill = new Bill();
		bill.setBillNumber(numbers.nextBillNumber());
		bill.setCustomerName(blankToNull(customerName));
		bill.setCustomerPhone(blankToNull(customerPhone));
		bill.setPaymentMode(paymentMode == null ? PaymentMode.CASH : paymentMode);
		bill.setSource(SaleSource.STORE);
		bill.setCreatedBy(username);

		BigDecimal subtotal = BigDecimal.ZERO;
		for (Map.Entry<Long, BigDecimal> e : merged.entrySet()) {
			Item item = items.findById(e.getKey()).orElseThrow(() -> new BusinessException("Item not found"));
			BigDecimal qty = e.getValue();
			if (item.getStock().compareTo(qty) < 0) {
				throw new BusinessException("Only " + item.getStock().stripTrailingZeros().toPlainString() + " "
						+ item.getUnit().getLabel() + " of " + item.getName() + " in stock");
			}
			item.setStock(item.getStock().subtract(qty));
			BillLine line = new BillLine();
			line.setItem(item);
			line.setItemName(item.getName());
			line.setSku(item.getSku());
			line.setUnitPrice(item.getPrice());
			line.setQuantity(qty);
			line.setLineTotal(Money.round(item.getPrice().multiply(qty)));
			bill.addLine(line);
			subtotal = subtotal.add(line.getLineTotal());
		}
		applyTotals(bill, subtotal, discount, taxPercent);
		Bill saved = bills.save(bill);
		for (BillLine line : saved.getLines()) {
			notifications.checkLowStock(line.getItem());
		}
		return saved;
	}

	/** Turns a delivered online order into a bill so it shows in the sales report. Stock was already taken. */
	@Transactional
	public Bill createOnlineBill(OnlineOrder order) {
		Bill bill = new Bill();
		bill.setBillNumber(numbers.nextBillNumber());
		bill.setCustomerName(order.getCustomerName());
		bill.setCustomerPhone(order.getCustomerPhone());
		bill.setPaymentMode(PaymentMode.COD);
		bill.setSource(SaleSource.ONLINE);
		bill.setCreatedBy("online-shop");
		for (OrderLine ol : order.getLines()) {
			BillLine line = new BillLine();
			line.setItem(ol.getItem());
			line.setItemName(ol.getItemName());
			line.setSku(ol.getItem() == null ? null : ol.getItem().getSku());
			line.setUnitPrice(ol.getUnitPrice());
			line.setQuantity(ol.getQuantity());
			line.setLineTotal(ol.getLineTotal());
			bill.addLine(line);
		}
		bill.setSubtotal(order.getSubtotal());
		bill.setDiscount(BigDecimal.ZERO);
		bill.setTaxPercent(order.getTaxPercent());
		bill.setTaxAmount(order.getTaxAmount());
		bill.setTotal(order.getTotal());
		return bills.save(bill);
	}

	public Bill get(Long id) {
		return bills.findById(id).orElseThrow(() -> new BusinessException("Bill not found"));
	}

	public List<Bill> recent(String q) {
		if (q == null || q.isBlank()) {
			return bills.findTop50ByOrderByCreatedAtDesc();
		}
		return bills.findByCustomerPhoneContainingOrBillNumberContainingIgnoreCaseOrderByCreatedAtDesc(q.trim(), q.trim());
	}

	static void applyTotals(Bill bill, BigDecimal subtotal, BigDecimal discount, BigDecimal taxPercent) {
		BigDecimal disc = Money.round(discount == null ? BigDecimal.ZERO : discount);
		BigDecimal tax = taxPercent == null ? BigDecimal.ZERO : taxPercent;
		if (disc.signum() < 0 || disc.compareTo(subtotal) > 0) {
			throw new BusinessException("Discount must be between 0 and the subtotal");
		}
		if (tax.signum() < 0 || tax.compareTo(new BigDecimal("100")) > 0) {
			throw new BusinessException("GST % must be between 0 and 100");
		}
		BigDecimal taxable = subtotal.subtract(disc);
		BigDecimal taxAmount = Money.percentOf(taxable, tax);
		bill.setSubtotal(Money.round(subtotal));
		bill.setDiscount(disc);
		bill.setTaxPercent(tax);
		bill.setTaxAmount(taxAmount);
		bill.setTotal(Money.round(taxable.add(taxAmount)));
	}

	static Map<Long, BigDecimal> merge(List<LineRequest> requested) {
		Map<Long, BigDecimal> merged = new LinkedHashMap<>();
		if (requested == null) {
			return merged;
		}
		for (LineRequest r : requested) {
			if (r == null || r.itemId() == null || r.quantity() == null) {
				continue;
			}
			if (r.quantity().signum() <= 0) {
				throw new BusinessException("Quantity must be more than zero");
			}
			merged.merge(r.itemId(), r.quantity(), BigDecimal::add);
		}
		return merged;
	}

	private static String blankToNull(String s) {
		return s == null || s.isBlank() ? null : s.trim();
	}
}
