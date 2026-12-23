package com.fabricstore.FabricStore.web;

import com.fabricstore.FabricStore.domain.Bill;
import com.fabricstore.FabricStore.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/reports")
public class ReportController {

	private final ReportService reports;

	public ReportController(ReportService reports) {
		this.reports = reports;
	}

	@GetMapping
	public String report(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to, Model model) {
		LocalDate[] range = range(from, to);
		model.addAttribute("report", reports.build(range[0], range[1]));
		return "reports/sales";
	}

	@GetMapping("/csv")
	public ResponseEntity<byte[]> csv(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
		LocalDate[] range = range(from, to);
		DateTimeFormatter when = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		StringBuilder sb = new StringBuilder("Bill No,Date,Customer,Phone,Source,Payment,Subtotal,Discount,GST,Total\n");
		for (Bill b : reports.bills(range[0], range[1])) {
			sb.append(String.join(",", b.getBillNumber(), b.getCreatedAt().format(when), csv(b.getCustomerName()),
					csv(b.getCustomerPhone()), b.getSource().name(), b.getPaymentMode().name(),
					b.getSubtotal().toPlainString(), b.getDiscount().toPlainString(),
					b.getTaxAmount().toPlainString(), b.getTotal().toPlainString())).append('\n');
		}
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sales-" + range[0] + "-to-" + range[1] + ".csv")
				.contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
				.body(sb.toString().getBytes(StandardCharsets.UTF_8));
	}

	private static LocalDate[] range(LocalDate from, LocalDate to) {
		LocalDate end = to == null ? LocalDate.now() : to;
		LocalDate start = from == null ? end.withDayOfMonth(1) : from;
		if (start.isAfter(end)) {
			LocalDate t = start;
			start = end;
			end = t;
		}
		return new LocalDate[] { start, end };
	}

	private static String csv(String s) {
		if (s == null) {
			return "";
		}
		String v = s;
		if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) {
			v = "'" + v;
		}
		return "\"" + v.replace("\"", "\"\"") + "\"";
	}
}
