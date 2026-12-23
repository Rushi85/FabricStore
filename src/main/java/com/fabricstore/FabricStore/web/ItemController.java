package com.fabricstore.FabricStore.web;

import com.fabricstore.FabricStore.domain.Item;
import com.fabricstore.FabricStore.domain.Unit;
import com.fabricstore.FabricStore.service.BusinessException;
import com.fabricstore.FabricStore.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/items")
public class ItemController {

	private final ItemService items;

	public ItemController(ItemService items) {
		this.items = items;
	}

	@GetMapping
	public String list(@RequestParam(required = false) String q, Model model) {
		model.addAttribute("items", items.list(q));
		model.addAttribute("q", q);
		return "items/list";
	}

	@GetMapping("/new")
	public String create(Model model) {
		model.addAttribute("item", new Item());
		return form(model);
	}

	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		model.addAttribute("item", items.get(id));
		return form(model);
	}

	@PostMapping
	public String save(@Valid @ModelAttribute("item") Item item, BindingResult errors, Model model, RedirectAttributes flash) {
		if (errors.hasErrors()) {
			return form(model);
		}
		try {
			Item saved = items.save(item);
			flash.addFlashAttribute("success", "Saved " + saved.getName());
			return "redirect:/items";
		}
		catch (BusinessException ex) {
			model.addAttribute("error", ex.getMessage());
			return form(model);
		}
	}

	@PostMapping("/{id}/stock")
	public String adjust(@PathVariable Long id, @RequestParam BigDecimal change, RedirectAttributes flash) {
		try {
			Item item = items.adjustStock(id, change);
			flash.addFlashAttribute("success", "Stock of " + item.getName() + " is now "
					+ item.getStock().stripTrailingZeros().toPlainString() + " " + item.getUnit().getLabel());
		}
		catch (BusinessException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/items";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes flash) {
		items.deactivate(id);
		flash.addFlashAttribute("success", "Item removed");
		return "redirect:/items";
	}

	private String form(Model model) {
		model.addAttribute("units", Unit.values());
		model.addAttribute("categories", items.categories());
		return "items/form";
	}
}
