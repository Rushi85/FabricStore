package com.fabricstore.FabricStore.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A completed sale: a counter bill, or a delivered online order. */
@Entity
@Table(name = "bills")
public class Bill {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 30)
	private String billNumber;

	private String customerName;
	private String customerPhone;

	@Column(nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal subtotal = BigDecimal.ZERO;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal discount = BigDecimal.ZERO;

	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal taxPercent = BigDecimal.ZERO;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal taxAmount = BigDecimal.ZERO;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal total = BigDecimal.ZERO;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PaymentMode paymentMode = PaymentMode.CASH;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private SaleSource source = SaleSource.STORE;

	private String createdBy;

	@OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("id")
	private List<BillLine> lines = new ArrayList<>();

	public void addLine(BillLine line) {
		line.setBill(this);
		lines.add(line);
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getBillNumber() { return billNumber; }
	public void setBillNumber(String billNumber) { this.billNumber = billNumber; }
	public String getCustomerName() { return customerName; }
	public void setCustomerName(String customerName) { this.customerName = customerName; }
	public String getCustomerPhone() { return customerPhone; }
	public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
	public BigDecimal getSubtotal() { return subtotal; }
	public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
	public BigDecimal getDiscount() { return discount; }
	public void setDiscount(BigDecimal discount) { this.discount = discount; }
	public BigDecimal getTaxPercent() { return taxPercent; }
	public void setTaxPercent(BigDecimal taxPercent) { this.taxPercent = taxPercent; }
	public BigDecimal getTaxAmount() { return taxAmount; }
	public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
	public BigDecimal getTotal() { return total; }
	public void setTotal(BigDecimal total) { this.total = total; }
	public PaymentMode getPaymentMode() { return paymentMode; }
	public void setPaymentMode(PaymentMode paymentMode) { this.paymentMode = paymentMode; }
	public SaleSource getSource() { return source; }
	public void setSource(SaleSource source) { this.source = source; }
	public String getCreatedBy() { return createdBy; }
	public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
	public List<BillLine> getLines() { return lines; }
	public void setLines(List<BillLine> lines) { this.lines = lines; }
}
