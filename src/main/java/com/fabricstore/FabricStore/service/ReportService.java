package com.fabricstore.FabricStore.service;

import com.fabricstore.FabricStore.domain.Bill;
import com.fabricstore.FabricStore.domain.BillLine;
import com.fabricstore.FabricStore.repo.BillRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class ReportService {

	private final BillRepository bills;

	public ReportService(BillRepository bills) {
		this.bills = bills;
	}

	public record Row(String label, long count, BigDecimal quantity, BigDecimal amount) {
	}

	public record SalesReport(LocalDate from, LocalDate to, long billCount, BigDecimal grossSales,
			BigDecimal discounts, BigDecimal tax, BigDecimal netSales, BigDecimal averageBill,
			List<Row> byDay, List<Row> byPaymentMode, List<Row> bySource, List<Row> topItems,
			List<Bill> bills, BigDecimal maxDayAmount) {
	}

	public List<Bill> bills(LocalDate from, LocalDate to) {
		return bills.findByCreatedAtBetweenOrderByCreatedAtAsc(from.atStartOfDay(), to.plusDays(1).atStartOfDay().minusNanos(1));
	}

	public BigDecimal salesTotal(LocalDate from, LocalDate to) {
		return bills(from, to).stream().map(Bill::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	public long billCount(LocalDate from, LocalDate to) {
		return bills(from, to).size();
	}

	public SalesReport build(LocalDate from, LocalDate to) {
		List<Bill> list = bills(from, to);
		BigDecimal gross = BigDecimal.ZERO, disc = BigDecimal.ZERO, tax = BigDecimal.ZERO, net = BigDecimal.ZERO;
		Map<String, Acc> byDay = new TreeMap<>();
		Map<String, Acc> byMode = new TreeMap<>();
		Map<String, Acc> bySource = new TreeMap<>();
		Map<String, Acc> byItem = new HashMap<>();
		for (Bill b : list) {
			gross = gross.add(b.getSubtotal());
			disc = disc.add(b.getDiscount());
			tax = tax.add(b.getTaxAmount());
			net = net.add(b.getTotal());
			byDay.computeIfAbsent(b.getCreatedAt().toLocalDate().toString(), k -> new Acc()).add(BigDecimal.ZERO, b.getTotal());
			byMode.computeIfAbsent(b.getPaymentMode().name(), k -> new Acc()).add(BigDecimal.ZERO, b.getTotal());
			bySource.computeIfAbsent(b.getSource().name(), k -> new Acc()).add(BigDecimal.ZERO, b.getTotal());
			for (BillLine l : b.getLines()) {
				String key = l.getItemName() + (l.getSku() == null ? "" : " (" + l.getSku() + ")");
				byItem.computeIfAbsent(key, k -> new Acc()).add(l.getQuantity(), l.getLineTotal());
			}
		}
		List<Row> top = toRows(byItem);
		top.sort(Comparator.comparing(Row::amount).reversed());
		if (top.size() > 10) {
			top = new ArrayList<>(top.subList(0, 10));
		}
		List<Row> dayRows = toRows(byDay);
		BigDecimal avg = list.isEmpty() ? BigDecimal.ZERO
				: net.divide(BigDecimal.valueOf(list.size()), 2, RoundingMode.HALF_UP);
		return new SalesReport(from, to, list.size(), Money.round(gross), Money.round(disc), Money.round(tax),
				Money.round(net), avg, dayRows, toRows(byMode), toRows(bySource), top, list,
				dayRows.stream().map(Row::amount).max(BigDecimal::compareTo).orElse(BigDecimal.ONE));
	}

	private static List<Row> toRows(Map<String, Acc> map) {
		List<Row> rows = new ArrayList<>();
		map.forEach((k, v) -> rows.add(new Row(k, v.count, v.quantity, Money.round(v.amount))));
		return rows;
	}

	private static final class Acc {
		long count;
		BigDecimal quantity = BigDecimal.ZERO;
		BigDecimal amount = BigDecimal.ZERO;

		void add(BigDecimal qty, BigDecimal amt) {
			count++;
			quantity = quantity.add(qty);
			amount = amount.add(amt);
		}
	}
}
