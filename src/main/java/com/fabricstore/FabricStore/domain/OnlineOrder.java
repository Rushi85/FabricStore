package com.fabricstore.FabricStore.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** An order placed in the online shop, paid by cash on delivery. */
@Entity
@Table(name = "online_orders")
public class OnlineOrder {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 30)
	private String orderNumber;

	@Column(nullable = false)
	private String customerName;

	@Column(nullable = false)
	private String customerPhone;

	@Column(nullable = false, length = 1000)
	private String address;

	private String note;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private OrderStatus status = OrderStatus.PLACED;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal subtotal = BigDecimal.ZERO;

	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal taxPercent = BigDecimal.ZERO;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal taxAmount = BigDecimal.ZERO;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal total = BigDecimal.ZERO;

	@Column(nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	private LocalDateTime updatedAt = LocalDateTime.now();

	/** The bill created when the order was delivered. */
	private Long billId;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("id")
	private List<OrderLine> lines = new ArrayList<>();

	public void addLine(OrderLine line) {
		line.setOrder(this);
		lines.add(line);
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getOrderNumber() { return orderNumber; }
	public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
	public String getCustomerName() { return customerName; }
	public void setCustomerName(String customerName) { this.customerName = customerName; }
	public String getCustomerPhone() { return customerPhone; }
	public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
	public String getAddress() { return address; }
	public void setAddress(String address) { this.address = address; }
	public String getNote() { return note; }
	public void setNote(String note) { this.note = note; }
	public OrderStatus getStatus() { return status; }
	public void setStatus(OrderStatus status) { this.status = status; }
	public BigDecimal getSubtotal() { return subtotal; }
	public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
	public BigDecimal getTaxPercent() { return taxPercent; }
	public void setTaxPercent(BigDecimal taxPercent) { this.taxPercent = taxPercent; }
	public BigDecimal getTaxAmount() { return taxAmount; }
	public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
	public BigDecimal getTotal() { return total; }
	public void setTotal(BigDecimal total) { this.total = total; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
	public LocalDateTime getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
	public Long getBillId() { return billId; }
	public void setBillId(Long billId) { this.billId = billId; }
	public List<OrderLine> getLines() { return lines; }
	public void setLines(List<OrderLine> lines) { this.lines = lines; }
}
