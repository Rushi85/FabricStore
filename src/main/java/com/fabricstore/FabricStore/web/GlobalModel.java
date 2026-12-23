package com.fabricstore.FabricStore.web;

import com.fabricstore.FabricStore.service.NotificationService;
import com.fabricstore.FabricStore.service.StoreSettings;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;

/** Values every page uses: store name, signed-in user, unread alerts. */
@ControllerAdvice
public class GlobalModel {

	private final StoreSettings settings;
	private final NotificationService notifications;

	public GlobalModel(StoreSettings settings, NotificationService notifications) {
		this.settings = settings;
		this.notifications = notifications;
	}

	@ModelAttribute
	public void addCommon(Model model, HttpServletRequest request) {
		model.addAttribute("store", settings);
		model.addAttribute("path", request.getRequestURI());
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		boolean loggedIn = auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
		model.addAttribute("loggedIn", loggedIn);
		if (loggedIn) {
			model.addAttribute("currentUser", auth.getName());
			model.addAttribute("isAdmin", auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
			model.addAttribute("unreadCount", notifications.unreadCount());
			model.addAttribute("unreadLatest", notifications.latestUnread());
		}
	}
}
