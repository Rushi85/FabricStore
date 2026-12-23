package com.fabricstore.FabricStore.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Every WhatsApp message the app sent or tried to send. */
@Entity
@Table(name = "message_log")
public class MessageLog {

	public enum Status { SENT, FAILED, NOT_CONFIGURED }

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 30)
	private String recipient;

	@Column(nullable = false, length = 2000)
	private String body;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Status status;

	@Column(length = 1000)
	private String detail;

	@Column(nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getRecipient() { return recipient; }
	public void setRecipient(String recipient) { this.recipient = recipient; }
	public String getBody() { return body; }
	public void setBody(String body) { this.body = body; }
	public Status getStatus() { return status; }
	public void setStatus(Status status) { this.status = status; }
	public String getDetail() { return detail; }
	public void setDetail(String detail) { this.detail = detail; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
