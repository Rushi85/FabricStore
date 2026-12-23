package com.fabricstore.FabricStore.web;

import com.fabricstore.FabricStore.service.NotificationService;
import com.fabricstore.FabricStore.service.WhatsAppService;
import com.fabricstore.FabricStore.domain.MessageLog;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NotificationController {

	private final NotificationService notifications;
	private final WhatsAppService whatsApp;

	public NotificationController(NotificationService notifications, WhatsAppService whatsApp) {
		this.notifications = notifications;
		this.whatsApp = whatsApp;
	}

	@GetMapping("/notifications")
	public String list(Model model) {
		model.addAttribute("notifications", notifications.latest());
		return "notifications";
	}

	@PostMapping("/notifications/{id}/read")
	public String read(@PathVariable Long id, @RequestParam(required = false) String next) {
		notifications.markRead(id);
		return "redirect:" + (next != null && next.startsWith("/") && !next.startsWith("//") ? next : "/notifications");
	}

	@PostMapping("/notifications/read-all")
	public String readAll() {
		notifications.markAllRead();
		return "redirect:/notifications";
	}

	@GetMapping("/messages")
	public String messages(Model model) {
		model.addAttribute("messages", whatsApp.latest());
		model.addAttribute("configured", whatsApp.isConfigured());
		return "messages";
	}

	@PostMapping("/messages/test")
	public String test(@RequestParam String phone, @RequestParam String body, RedirectAttributes flash) {
		MessageLog log = whatsApp.send(phone, body);
		if (log.getStatus() == MessageLog.Status.SENT) {
			flash.addFlashAttribute("success", "Message sent to " + log.getRecipient());
		}
		else {
			flash.addFlashAttribute("error", "Not sent: " + log.getDetail());
		}
		return "redirect:/messages";
	}
}
