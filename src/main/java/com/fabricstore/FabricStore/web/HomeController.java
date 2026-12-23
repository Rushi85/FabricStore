package com.fabricstore.FabricStore.web;

import com.fabricstore.FabricStore.service.ItemService;
import com.fabricstore.FabricStore.service.NotificationService;
import com.fabricstore.FabricStore.service.OrderService;
import com.fabricstore.FabricStore.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class HomeController {

	private final ReportService reports;
	private final ItemService items;
	private final OrderService orders;
	private final NotificationService notifications;

	public HomeController(ReportService reports, ItemService items, OrderService orders, NotificationService notifications) {
		this.reports = reports;
		this.items = items;
		this.orders = orders;
		this.notifications = notifications;
	}

	@GetMapping("/")
	public String root() {
		return "redirect:/shop";
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		LocalDate today = LocalDate.now();
		model.addAttribute("todaySales", reports.salesTotal(today, today));
		model.addAttribute("todayBills", reports.billCount(today, today));
		model.addAttribute("monthSales", reports.salesTotal(today.withDayOfMonth(1), today));
		model.addAttribute("openOrders", orders.openCount());
		model.addAttribute("lowStock", items.lowStock());
		model.addAttribute("recentAlerts", notifications.latest().stream().limit(8).toList());
		return "dashboard";
	}
}
