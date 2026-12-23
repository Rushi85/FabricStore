package com.fabricstore.FabricStore.web;

import com.fabricstore.FabricStore.domain.AppUser;
import com.fabricstore.FabricStore.repo.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class UserController {

	private final AppUserRepository users;
	private final PasswordEncoder encoder;

	public UserController(AppUserRepository users, PasswordEncoder encoder) {
		this.users = users;
		this.encoder = encoder;
	}

	@GetMapping("/users")
	public String list(Model model) {
		model.addAttribute("users", users.findAllByOrderByUsernameAsc());
		model.addAttribute("roles", AppUser.Role.values());
		return "users";
	}

	@PostMapping("/users")
	public String create(@RequestParam String username, @RequestParam(required = false) String fullName,
			@RequestParam String password, @RequestParam AppUser.Role role, RedirectAttributes flash) {
		String name = username.trim();
		if (!name.matches("[A-Za-z0-9._-]{3,50}")) {
			flash.addFlashAttribute("error", "Username must be 3-50 letters, numbers, dots, dashes or underscores");
		}
		else if (password.length() < 8) {
			flash.addFlashAttribute("error", "Password must be at least 8 characters");
		}
		else if (users.existsByUsernameIgnoreCase(name)) {
			flash.addFlashAttribute("error", "Username " + name + " is already taken");
		}
		else {
			AppUser u = new AppUser();
			u.setUsername(name);
			u.setFullName(fullName);
			u.setRole(role);
			u.setPasswordHash(encoder.encode(password));
			users.save(u);
			flash.addFlashAttribute("success", "Created " + role + " login " + name);
		}
		return "redirect:/users";
	}

	@PostMapping("/users/{id}/toggle")
	@Transactional
	public String toggle(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
		users.findById(id).ifPresent(u -> {
			if (u.getUsername().equalsIgnoreCase(principal.getName())) {
				flash.addFlashAttribute("error", "You cannot disable your own login");
			}
			else {
				u.setEnabled(!u.isEnabled());
				flash.addFlashAttribute("success", u.getUsername() + (u.isEnabled() ? " enabled" : " disabled"));
			}
		});
		return "redirect:/users";
	}

	@PostMapping("/users/{id}/password")
	@Transactional
	public String reset(@PathVariable Long id, @RequestParam String password, RedirectAttributes flash) {
		if (password.length() < 8) {
			flash.addFlashAttribute("error", "Password must be at least 8 characters");
			return "redirect:/users";
		}
		users.findById(id).ifPresent(u -> {
			u.setPasswordHash(encoder.encode(password));
			flash.addFlashAttribute("success", "Password changed for " + u.getUsername());
		});
		return "redirect:/users";
	}

	@GetMapping("/account/password")
	public String passwordForm() {
		return "password";
	}

	@PostMapping("/account/password")
	@Transactional
	public String changePassword(@RequestParam String current, @RequestParam String password,
			@RequestParam String confirm, Principal principal, RedirectAttributes flash) {
		AppUser u = users.findByUsernameIgnoreCase(principal.getName()).orElseThrow();
		if (!encoder.matches(current, u.getPasswordHash())) {
			flash.addFlashAttribute("error", "Current password is wrong");
		}
		else if (password.length() < 8) {
			flash.addFlashAttribute("error", "New password must be at least 8 characters");
		}
		else if (!password.equals(confirm)) {
			flash.addFlashAttribute("error", "The two new passwords do not match");
		}
		else {
			u.setPasswordHash(encoder.encode(password));
			flash.addFlashAttribute("success", "Password changed");
		}
		return "redirect:/account/password";
	}
}
