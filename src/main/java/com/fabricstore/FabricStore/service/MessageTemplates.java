package com.fabricstore.FabricStore.service;

import com.fabricstore.FabricStore.domain.Bill;
import com.fabricstore.FabricStore.domain.BillLine;
import com.fabricstore.FabricStore.domain.OnlineOrder;
import com.fabricstore.FabricStore.domain.OrderLine;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Component
public class MessageTemplates {

	private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");

	private final StoreSettings settings;

	public MessageTemplates(StoreSettings settings) {
		this.settings = settings;
	}

	public String bill(Bill bill) {
		StringBuilder sb = new StringBuilder();
		sb.append("*").append(settings.getName()).append("*\n");
		sb.append("Bill ").append(bill.getBillNumber()).append(" | ").append(bill.getCreatedAt().format(WHEN)).append("\n\n");
		for (BillLine l : bill.getLines()) {
			sb.append(l.getItemName()).append(" x ").append(qty(l.getQuantity()))
					.append(" = ").append(Money.format(l.getLineTotal())).append("\n");
		}
		sb.append("\nSubtotal: ").append(Money.format(bill.getSubtotal()));
		if (bill.getDiscount().signum() > 0) {
			sb.append("\nDiscount: -").append(Money.format(bill.getDiscount()));
		}
		if (bill.getTaxAmount().signum() > 0) {
			sb.append("\nGST ").append(qty(bill.getTaxPercent())).append("%: ").append(Money.format(bill.getTaxAmount()));
		}
		sb.append("\n*Total: ").append(Money.format(bill.getTotal())).append("* (").append(bill.getPaymentMode()).append(")");
		sb.append("\n\nThank you for shopping with us!");
		return sb.toString();
	}

	public String orderPlaced(OnlineOrder order) {
		StringBuilder sb = new StringBuilder();
		sb.append("*").append(settings.getName()).append("*\n");
		sb.append("Hi ").append(order.getCustomerName()).append(", we received your order ")
				.append(order.getOrderNumber()).append(".\n\n");
		for (OrderLine l : order.getLines()) {
			sb.append(l.getItemName()).append(" x ").append(qty(l.getQuantity()))
					.append(" = ").append(Money.format(l.getLineTotal())).append("\n");
		}
		sb.append("\n*Total: ").append(Money.format(order.getTotal())).append("* - pay cash on delivery.");
		return sb.toString();
	}

	public String orderStatus(OnlineOrder order) {
		String text = switch (order.getStatus()) {
			case CONFIRMED -> "is confirmed and being packed.";
			case SHIPPED -> "is on the way.";
			case DELIVERED -> "has been delivered. Thank you for shopping with us!";
			case CANCELLED -> "has been cancelled. Please call us if this is unexpected.";
			case PLACED -> "has been received.";
		};
		return "*" + settings.getName() + "*\nHi " + order.getCustomerName() + ", your order "
				+ order.getOrderNumber() + " (" + Money.format(order.getTotal()) + ") " + text;
	}

	private static String qty(BigDecimal q) {
		return q.stripTrailingZeros().toPlainString();
	}
}
