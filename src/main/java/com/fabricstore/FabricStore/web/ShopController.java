package com.fabricstore.FabricStore.web;

import com.fabricstore.FabricStore.domain.Item;
import com.fabricstore.FabricStore.domain.OnlineOrder;
import com.fabricstore.FabricStore.repo.ItemRepository;
import com.fabricstore.FabricStore.service.BusinessException;
import com.fabricstore.FabricStore.service.Money;
import com.fabricstore.FabricStore.service.OrderService;
import com.fabricstore.FabricStore.service.StoreSettings;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;

/** The public online shop: browse, cart, cash-on-delivery checkout. */
@Controller
@RequestMapping("/shop")
public class ShopController {

	public record CartLine(Item item, BigDecimal quantity, BigDecimal lineTotal) {
	}

	private static final String LAST_ORDERS = "shopOrders";

	private final ItemRepository items;
	private final OrderService orders;
	private final ShopCart cart;
	private final StoreSettings settings;

	public ShopController(ItemRepository items, OrderService orders, ShopCart cart, StoreSettings settings) {
		this.items = items;
		this.orders = orders;
		this.cart = cart;
		this.settings = settings;
	}

	@GetMapping
	public String browse(@RequestParam(required = false) String category, @RequestParam(required = false) String q, Model model) {
		List<Item> list = items.findByActiveTrueAndOnlineVisibleTrueOrderByNameAsc().stream()
				.filter(i -> category == null || category.isBlank() || category.equalsIgnoreCase(i.getCategory()))
				.filter(i -> q == null || q.isBlank() || (i.getName() + " " + i.getColor() + " " + i.getFabricType())
						.toLowerCase().contains(q.toLowerCase()))
				.toList();
		model.addAttribute("items", list);
		model.addAttribute("categories", items.findCategories());
		model.addAttribute("category", category);
		model.addAttribute("q", q);
		model.addAttribute("cartSize", cart.getSize());
		return "shop/browse";
	}

	@PostMapping("/cart/add")
	public String add(@RequestParam Long itemId, @RequestParam(defaultValue = "1") BigDecimal qty, RedirectAttributes flash) {
		Optional<Item> item = items.findById(itemId).filter(i -> i.isActive() && i.isOnlineVisible());
		if (item.isEmpty() || qty.signum() <= 0) {
			flash.addFlashAttribute("error", "That item is not available");
			return "redirect:/shop";
		}
		cart.add(itemId, qty);
		flash.addFlashAttribute("success", item.get().getName() + " added to your cart");
		return "redirect:/shop";
	}

	@GetMapping("/cart")
	public String viewCart(Model model) {
		fillCart(model);
		return "shop/cart";
	}

	@PostMapping("/cart/update")
	public String update(@RequestParam Long itemId, @RequestParam BigDecimal qty) {
		cart.set(itemId, qty);
		return "redirect:/shop/cart";
	}

	@GetMapping("/checkout")
	public String checkout(Model model) {
		if (cart.getSize() == 0) {
			return "redirect:/shop/cart";
		}
		fillCart(model);
		return "shop/checkout";
	}

	@PostMapping("/checkout")
	public String placeOrder(@RequestParam String name, @RequestParam String phone, @RequestParam String address,
			@RequestParam(required = false) String note, HttpSession session, RedirectAttributes flash) {
		try {
			OnlineOrder order = orders.place(cart.getLines(), name, phone, address, note);
			cart.clear();
			@SuppressWarnings("unchecked")
			Set<String> mine = (Set<String>) session.getAttribute(LAST_ORDERS);
			if (mine == null) {
				mine = new HashSet<>();
			}
			mine.add(order.getOrderNumber());
			session.setAttribute(LAST_ORDERS, mine);
			return "redirect:/shop/order/" + order.getOrderNumber();
		}
		catch (BusinessException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
			flash.addFlashAttribute("form", Map.of("name", name, "phone", phone, "address", address, "note", note == null ? "" : note));
			return "redirect:/shop/checkout";
		}
	}

	/** Order confirmation: only shown in the browser that placed the order. */
	@GetMapping("/order/{number}")
	public String confirmation(@PathVariable String number, HttpSession session, Model model) {
		@SuppressWarnings("unchecked")
		Set<String> mine = (Set<String>) session.getAttribute(LAST_ORDERS);
		if (mine == null || !mine.contains(number)) {
			return "redirect:/shop";
		}
		model.addAttribute("order", orders.getByNumber(number));
		return "shop/confirmation";
	}

	private void fillCart(Model model) {
		List<CartLine> lines = new ArrayList<>();
		BigDecimal subtotal = BigDecimal.ZERO;
		for (Map.Entry<Long, BigDecimal> e : cart.getLines().entrySet()) {
			Optional<Item> item = items.findById(e.getKey());
			if (item.isEmpty()) {
				cart.set(e.getKey(), null);
				continue;
			}
			BigDecimal total = Money.round(item.get().getPrice().multiply(e.getValue()));
			lines.add(new CartLine(item.get(), e.getValue(), total));
			subtotal = subtotal.add(total);
		}
		BigDecimal tax = Money.percentOf(subtotal, settings.getGstPercent());
		model.addAttribute("lines", lines);
		model.addAttribute("subtotal", Money.round(subtotal));
		model.addAttribute("tax", tax);
		model.addAttribute("total", Money.round(subtotal.add(tax)));
		model.addAttribute("cartSize", cart.getSize());
	}
}
