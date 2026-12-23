package com.fabricstore.FabricStore.web;

import com.fabricstore.FabricStore.domain.OnlineOrder;
import com.fabricstore.FabricStore.domain.OrderStatus;
import com.fabricstore.FabricStore.service.BusinessException;
import com.fabricstore.FabricStore.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class OrderController {

	private final OrderService orders;

	public OrderController(OrderService orders) {
		this.orders = orders;
	}

	@GetMapping
	public String list(@RequestParam(required = false) OrderStatus status, Model model) {
		model.addAttribute("orders", orders.list(status));
		model.addAttribute("status", status);
		model.addAttribute("statuses", OrderStatus.values());
		return "orders/list";
	}

	@GetMapping("/{id}")
	public String view(@PathVariable Long id, Model model) {
		model.addAttribute("order", orders.get(id));
		model.addAttribute("statuses", OrderStatus.values());
		return "orders/view";
	}

	@PostMapping("/{id}/status")
	public String status(@PathVariable Long id, @RequestParam OrderStatus status,
			@RequestParam(defaultValue = "false") boolean notifyCustomer, RedirectAttributes flash) {
		try {
			OnlineOrder order = orders.updateStatus(id, status, notifyCustomer);
			flash.addFlashAttribute("success", "Order " + order.getOrderNumber() + " is now " + order.getStatus()
					+ (notifyCustomer ? " (customer notified on WhatsApp)" : ""));
		}
		catch (BusinessException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/orders/" + id;
	}
}
