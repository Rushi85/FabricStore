package com.fabricstore.FabricStore.service;

import com.fabricstore.FabricStore.repo.BillRepository;
import com.fabricstore.FabricStore.repo.OnlineOrderRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Readable numbers such as B-20261223-0007 (bill) and ORD-20261223-0003 (online order). */
@Component
public class NumberGenerator {

	private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

	private final BillRepository bills;
	private final OnlineOrderRepository orders;

	public NumberGenerator(BillRepository bills, OnlineOrderRepository orders) {
		this.bills = bills;
		this.orders = orders;
	}

	public synchronized String nextBillNumber() {
		String prefix = "B-" + LocalDate.now().format(DAY) + "-";
		return prefix + String.format("%04d", bills.countByBillNumberStartingWith(prefix) + 1);
	}

	public synchronized String nextOrderNumber() {
		String prefix = "ORD-" + LocalDate.now().format(DAY) + "-";
		return prefix + String.format("%04d", orders.countByOrderNumberStartingWith(prefix) + 1);
	}
}
