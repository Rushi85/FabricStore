package com.fabricstore.FabricStore.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "bill_lines")
public class BillLine {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	private Bill bill;

	@ManyToOne
	private Item item;

	/** Copied from the item so old bills stay correct after an item is edited. */
	@Column(nullable = false)
	private String itemName;

	private String sku;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal unitPrice;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal quantity;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal lineTotal;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Bill getBill() { return bill; }
	public void setBill(Bill bill) { this.bill = bill; }
	public Item getItem() { return item; }
	public void setItem(Item item) { this.item = item; }
	public String getItemName() { return itemName; }
	public void setItemName(String itemName) { this.itemName = itemName; }
	public String getSku() { return sku; }
	public void setSku(String sku) { this.sku = sku; }
	public BigDecimal getUnitPrice() { return unitPrice; }
	public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
	public BigDecimal getQuantity() { return quantity; }
	public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
	public BigDecimal getLineTotal() { return lineTotal; }
	public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
}
