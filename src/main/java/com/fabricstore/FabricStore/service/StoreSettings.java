package com.fabricstore.FabricStore.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Store details and switches read from application.properties / environment variables. */
@Component
public class StoreSettings {

	@Value("${app.store.name}")
	private String name;

	@Value("${app.store.tagline:}")
	private String tagline;

	@Value("${app.store.address}")
	private String address;

	@Value("${app.store.phone}")
	private String phone;

	@Value("${app.store.gst-percent}")
	private BigDecimal gstPercent;

	@Value("${app.store.default-country-code}")
	private String defaultCountryCode;

	@Value("${app.whatsapp.owner-number}")
	private String ownerWhatsApp;

	public String getName() { return name; }
	public String getTagline() { return tagline; }
	public String getAddress() { return address; }
	public String getPhone() { return phone; }
	public BigDecimal getGstPercent() { return gstPercent; }
	public String getDefaultCountryCode() { return defaultCountryCode; }
	public String getOwnerWhatsApp() { return ownerWhatsApp; }
}
