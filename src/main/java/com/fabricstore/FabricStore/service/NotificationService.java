package com.fabricstore.FabricStore.service;

import com.fabricstore.FabricStore.domain.Item;
import com.fabricstore.FabricStore.domain.Notification;
import com.fabricstore.FabricStore.repo.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

	private final NotificationRepository repository;
	private final WhatsAppService whatsApp;
	private final StoreSettings settings;

	public NotificationService(NotificationRepository repository, WhatsAppService whatsApp, StoreSettings settings) {
		this.repository = repository;
		this.whatsApp = whatsApp;
		this.settings = settings;
	}

	@Transactional
	public Notification notify(Notification.Type type, String message, String link) {
		return repository.save(new Notification(type, message, link));
	}

	/** In-app alert, plus a WhatsApp message to the owner when an owner number is set. */
	@Transactional
	public void notifyOwner(Notification.Type type, String message, String link) {
		notify(type, message, link);
		if (settings.getOwnerWhatsApp() != null && !settings.getOwnerWhatsApp().isBlank()) {
			whatsApp.sendLater(settings.getOwnerWhatsApp(), settings.getName() + ": " + message);
		}
	}

	@Transactional
	public void checkLowStock(Item item) {
		if (item.isLowStock()) {
			notifyOwner(Notification.Type.LOW_STOCK,
					"Low stock: " + item.getName() + " (" + item.getSku() + ") has "
							+ item.getStock().stripTrailingZeros().toPlainString() + " " + item.getUnit().getLabel() + " left",
					"/items/" + item.getId() + "/edit");
		}
	}

	public long unreadCount() {
		return repository.countByReadFlagFalse();
	}

	public List<Notification> latest() {
		return repository.findTop100ByOrderByCreatedAtDesc();
	}

	public List<Notification> latestUnread() {
		return repository.findTop5ByReadFlagFalseOrderByCreatedAtDesc();
	}

	@Transactional
	public void markRead(Long id) {
		repository.findById(id).ifPresent(n -> n.setReadFlag(true));
	}

	@Transactional
	public void markAllRead() {
		repository.markAllRead();
	}
}
