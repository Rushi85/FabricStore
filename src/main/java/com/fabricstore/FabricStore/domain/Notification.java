package com.fabricstore.FabricStore.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** An alert shown to staff inside the app (bell icon). */
@Entity
@Table(name = "notifications")
public class Notification {

	public enum Type { NEW_ORDER, LOW_STOCK, SALE, SYSTEM }

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Type type;

	@Column(nullable = false, length = 500)
	private String message;

	private String link;

	private boolean readFlag;

	@Column(nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	public Notification() {
	}

	public Notification(Type type, String message, String link) {
		this.type = type;
		this.message = message;
		this.link = link;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Type getType() { return type; }
	public void setType(Type type) { this.type = type; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
	public String getLink() { return link; }
	public void setLink(String link) { this.link = link; }
	public boolean isReadFlag() { return readFlag; }
	public void setReadFlag(boolean readFlag) { this.readFlag = readFlag; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
