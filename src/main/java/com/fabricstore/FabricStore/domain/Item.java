package com.fabricstore.FabricStore.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A product in the store: a ready-made garment sold by piece or a fabric sold by metre. */
@Entity
@Table(name = "items")
public class Item {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Column(nullable = false, unique = true, length = 40)
	private String sku;

	@NotBlank
	@Column(nullable = false)
	private String name;

	private String category;
	private String fabricType;
	private String color;
	private String size;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private Unit unit = Unit.PIECE;

	@NotNull
	@DecimalMin("0.00")
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal price = BigDecimal.ZERO;

	@NotNull
	@DecimalMin("0.00")
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal stock = BigDecimal.ZERO;

	@NotNull
	@DecimalMin("0.00")
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal lowStockThreshold = new BigDecimal("5");

	@Column(length = 1000)
	private String description;

	private String imageUrl;

	/** Shown in the online shop. */
	private boolean onlineVisible = true;

	private boolean active = true;

	private LocalDateTime createdAt = LocalDateTime.now();

	public boolean isLowStock() {
		return stock.compareTo(lowStockThreshold) <= 0;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getSku() { return sku; }
	public void setSku(String sku) { this.sku = sku; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getCategory() { return category; }
	public void setCategory(String category) { this.category = category; }
	public String getFabricType() { return fabricType; }
	public void setFabricType(String fabricType) { this.fabricType = fabricType; }
	public String getColor() { return color; }
	public void setColor(String color) { this.color = color; }
	public String getSize() { return size; }
	public void setSize(String size) { this.size = size; }
	public Unit getUnit() { return unit; }
	public void setUnit(Unit unit) { this.unit = unit; }
	public BigDecimal getPrice() { return price; }
	public void setPrice(BigDecimal price) { this.price = price; }
	public BigDecimal getStock() { return stock; }
	public void setStock(BigDecimal stock) { this.stock = stock; }
	public BigDecimal getLowStockThreshold() { return lowStockThreshold; }
	public void setLowStockThreshold(BigDecimal lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public String getImageUrl() { return imageUrl; }
	public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
	public boolean isOnlineVisible() { return onlineVisible; }
	public void setOnlineVisible(boolean onlineVisible) { this.onlineVisible = onlineVisible; }
	public boolean isActive() { return active; }
	public void setActive(boolean active) { this.active = active; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
