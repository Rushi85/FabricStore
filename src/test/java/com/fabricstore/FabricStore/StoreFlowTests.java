package com.fabricstore.FabricStore;

import com.fabricstore.FabricStore.domain.*;
import com.fabricstore.FabricStore.repo.BillRepository;
import com.fabricstore.FabricStore.repo.ItemRepository;
import com.fabricstore.FabricStore.repo.MessageLogRepository;
import com.fabricstore.FabricStore.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class StoreFlowTests {

	@Autowired ItemRepository items;
	@Autowired BillRepository bills;
	@Autowired MessageLogRepository messages;
	@Autowired BillingService billing;
	@Autowired OrderService orders;
	@Autowired ReportService reports;
	@Autowired WhatsAppService whatsApp;

	private Item newItem(String sku, String price, String stock) {
		Item i = new Item();
		i.setSku(sku);
		i.setName("Test " + sku);
		i.setPrice(new BigDecimal(price));
		i.setStock(new BigDecimal(stock));
		i.setLowStockThreshold(new BigDecimal("2"));
		return items.save(i);
	}

	@Test
	void billComputesTotalsAndReducesStock() {
		Item a = newItem("T-BILL-A", "1000.00", "10");
		Item b = newItem("T-BILL-B", "250.00", "40");
		Bill bill = billing.createStoreBill("Ravi", "9876543210",
				List.of(new LineRequest(a.getId(), new BigDecimal("2")), new LineRequest(b.getId(), new BigDecimal("2.5"))),
				new BigDecimal("125"), new BigDecimal("5"), PaymentMode.UPI, "admin");

		// 2000 + 625 = 2625, minus 125 = 2500, + 5% GST 125 = 2625
		assertEquals(new BigDecimal("2625.00"), bill.getSubtotal());
		assertEquals(new BigDecimal("125.00"), bill.getTaxAmount());
		assertEquals(new BigDecimal("2625.00"), bill.getTotal());
		assertTrue(bill.getBillNumber().startsWith("B-"));
		assertEquals(0, new BigDecimal("8").compareTo(items.findById(a.getId()).orElseThrow().getStock()));
		assertEquals(0, new BigDecimal("37.5").compareTo(items.findById(b.getId()).orElseThrow().getStock()));
	}

	@Test
	void billRejectsMoreThanStock() {
		Item a = newItem("T-STOCK", "100", "1");
		BusinessException ex = assertThrows(BusinessException.class, () -> billing.createStoreBill(null, null,
				List.of(new LineRequest(a.getId(), new BigDecimal("3"))), null, null, PaymentMode.CASH, "admin"));
		assertTrue(ex.getMessage().contains("in stock"));
		assertEquals(0, BigDecimal.ONE.compareTo(items.findById(a.getId()).orElseThrow().getStock()));
	}

	@Test
	void onlineOrderReservesStockAndCancelRestoresIt() {
		Item a = newItem("T-ORD-C", "500", "5");
		OnlineOrder order = orders.place(Map.of(a.getId(), new BigDecimal("2")), "Asha", "9876500000", "12 MG Road", null);
		assertEquals(OrderStatus.PLACED, order.getStatus());
		assertEquals(new BigDecimal("1050.00"), order.getTotal());
		assertEquals(0, new BigDecimal("3").compareTo(items.findById(a.getId()).orElseThrow().getStock()));

		orders.updateStatus(order.getId(), OrderStatus.CANCELLED, false);
		assertEquals(0, new BigDecimal("5").compareTo(items.findById(a.getId()).orElseThrow().getStock()));
	}

	@Test
	void deliveredOrderBecomesOnlineBillInReport() {
		Item a = newItem("T-ORD-D", "300", "5");
		OnlineOrder order = orders.place(Map.of(a.getId(), BigDecimal.ONE), "Meena", "9876511111", "5 Park St", "Call first");
		OnlineOrder delivered = orders.updateStatus(order.getId(), OrderStatus.DELIVERED, false);
		assertNotNull(delivered.getBillId());
		Bill bill = bills.findById(delivered.getBillId()).orElseThrow();
		assertEquals(SaleSource.ONLINE, bill.getSource());
		assertEquals(PaymentMode.COD, bill.getPaymentMode());
		assertEquals(order.getTotal(), bill.getTotal());

		ReportService.SalesReport report = reports.build(LocalDate.now(), LocalDate.now());
		assertTrue(report.bySource().stream().anyMatch(r -> r.label().equals("ONLINE")));
		assertThrows(BusinessException.class, () -> orders.updateStatus(order.getId(), OrderStatus.CANCELLED, false));
	}

	@Test
	void whatsAppWithoutTwilioIsRecordedNotSent() {
		assertFalse(whatsApp.isConfigured());
		assertEquals("+919876543210", whatsApp.normalize("098765 43210"));
		MessageLog log = whatsApp.send("9876543210", "Hello");
		assertEquals(MessageLog.Status.NOT_CONFIGURED, log.getStatus());
		assertTrue(messages.findById(log.getId()).isPresent());
	}
}
