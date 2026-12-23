package com.fabricstore.FabricStore.web;

import com.fabricstore.FabricStore.domain.Bill;
import com.fabricstore.FabricStore.domain.MessageLog;
import com.fabricstore.FabricStore.domain.PaymentMode;
import com.fabricstore.FabricStore.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class BillingController {

	private final BillingService billing;
	private final ItemService items;
	private final WhatsAppService whatsApp;
	private final MessageTemplates templates;
	private final StoreSettings settings;

	public BillingController(BillingService billing, ItemService items, WhatsAppService whatsApp,
			MessageTemplates templates, StoreSettings settings) {
		this.billing = billing;
		this.items = items;
		this.whatsApp = whatsApp;
		this.templates = templates;
		this.settings = settings;
	}

	@GetMapping("/billing/new")
	public String newBill(Model model) {
		model.addAttribute("items", items.list(null));
		model.addAttribute("modes", List.of(PaymentMode.CASH, PaymentMode.CARD, PaymentMode.UPI));
		model.addAttribute("gst", settings.getGstPercent());
		model.addAttribute("whatsAppReady", whatsApp.isConfigured());
		return "billing/new";
	}

	@PostMapping("/billing")
	public String create(@RequestParam(required = false) String customerName,
			@RequestParam(required = false) String customerPhone,
			@RequestParam(name = "itemId", required = false) List<Long> itemIds,
			@RequestParam(name = "qty", required = false) List<BigDecimal> quantities,
			@RequestParam(required = false) BigDecimal discount,
			@RequestParam(required = false) BigDecimal taxPercent,
			@RequestParam(defaultValue = "CASH") PaymentMode paymentMode,
			@RequestParam(defaultValue = "false") boolean sendWhatsApp,
			Principal principal, RedirectAttributes flash) {
		List<LineRequest> lines = new ArrayList<>();
		if (itemIds != null && quantities != null) {
			for (int i = 0; i < Math.min(itemIds.size(), quantities.size()); i++) {
				lines.add(new LineRequest(itemIds.get(i), quantities.get(i)));
			}
		}
		try {
			Bill bill = billing.createStoreBill(customerName, customerPhone, lines, discount, taxPercent,
					paymentMode, principal.getName());
			if (sendWhatsApp && bill.getCustomerPhone() != null) {
				whatsApp.sendLater(bill.getCustomerPhone(), templates.bill(bill));
			}
			flash.addFlashAttribute("success", "Bill " + bill.getBillNumber() + " saved"
					+ (sendWhatsApp && bill.getCustomerPhone() != null ? " and sent on WhatsApp" : ""));
			return "redirect:/bills/" + bill.getId();
		}
		catch (BusinessException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
			return "redirect:/billing/new";
		}
	}

	@GetMapping("/bills")
	public String list(@RequestParam(required = false) String q, Model model) {
		model.addAttribute("bills", billing.recent(q));
		model.addAttribute("q", q);
		return "billing/list";
	}

	@GetMapping("/bills/{id}")
	public String view(@PathVariable Long id, Model model) {
		model.addAttribute("bill", billing.get(id));
		return "billing/view";
	}

	@PostMapping("/bills/{id}/whatsapp")
	public String resend(@PathVariable Long id, @RequestParam(required = false) String phone, RedirectAttributes flash) {
		Bill bill = billing.get(id);
		String to = phone != null && !phone.isBlank() ? phone : bill.getCustomerPhone();
		if (to == null || to.isBlank()) {
			flash.addFlashAttribute("error", "Enter a phone number to send the bill to");
		}
		else {
			MessageLog log = whatsApp.send(to, templates.bill(bill));
			if (log.getStatus() == MessageLog.Status.SENT) {
				flash.addFlashAttribute("success", "Bill sent on WhatsApp to " + log.getRecipient());
			}
			else {
				flash.addFlashAttribute("error", "WhatsApp not sent: " + log.getDetail());
			}
		}
		return "redirect:/bills/" + id;
	}
}
