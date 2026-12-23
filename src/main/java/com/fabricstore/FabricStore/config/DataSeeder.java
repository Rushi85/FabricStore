package com.fabricstore.FabricStore.config;

import com.fabricstore.FabricStore.domain.AppUser;
import com.fabricstore.FabricStore.domain.Item;
import com.fabricstore.FabricStore.domain.Unit;
import com.fabricstore.FabricStore.repo.AppUserRepository;
import com.fabricstore.FabricStore.repo.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;

/** On the first start: creates the admin login and a few sample items. */
@Component
public class DataSeeder implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

	private final AppUserRepository users;
	private final ItemRepository items;
	private final PasswordEncoder encoder;
	private final String adminUsername;
	private final String adminPassword;

	public DataSeeder(AppUserRepository users, ItemRepository items, PasswordEncoder encoder,
			@Value("${app.admin.username}") String adminUsername,
			@Value("${app.admin.password}") String adminPassword) {
		this.users = users;
		this.items = items;
		this.encoder = encoder;
		this.adminUsername = adminUsername;
		this.adminPassword = adminPassword;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (users.countByRole(AppUser.Role.ADMIN) == 0) {
			boolean generated = adminPassword == null || adminPassword.isBlank();
			String password = generated ? randomPassword() : adminPassword;
			AppUser admin = new AppUser();
			admin.setUsername(adminUsername);
			admin.setFullName("Store Owner");
			admin.setRole(AppUser.Role.ADMIN);
			admin.setPasswordHash(encoder.encode(password));
			users.save(admin);
			if (generated) {
				log.warn("\n\n  Created admin login -> username: {}  password: {}\n"
						+ "  Change it after logging in (top-right menu > Change password).\n", adminUsername, password);
			}
			else {
				log.info("Created admin login '{}' with the password from ADMIN_PASSWORD", adminUsername);
			}
		}
		if (items.count() == 0) {
			item("SAR-001", "Kanchipuram Silk Saree", "Sarees", "Silk", "Maroon", "Free", Unit.PIECE, "8500", "6");
			item("SAR-002", "Cotton Handloom Saree", "Sarees", "Cotton", "Sky Blue", "Free", Unit.PIECE, "1450", "14");
			item("KUR-001", "Men's Linen Kurta", "Men", "Linen", "White", "L", Unit.PIECE, "1299", "20");
			item("SHI-001", "Formal Cotton Shirt", "Men", "Cotton", "Light Grey", "M", Unit.PIECE, "899", "3");
			item("DRS-001", "Anarkali Dress Material", "Women", "Georgette", "Peach", "Free", Unit.PIECE, "2199", "9");
			item("FAB-001", "Pure Cotton Fabric", "Fabric", "Cotton", "Off White", "-", Unit.METER, "180", "120");
			item("FAB-002", "Raw Silk Fabric", "Fabric", "Silk", "Gold", "-", Unit.METER, "650", "40");
			item("KID-001", "Kids Lehenga Set", "Kids", "Net", "Pink", "6-7Y", Unit.PIECE, "1599", "4");
			log.info("Added 8 sample items");
		}
	}

	private void item(String sku, String name, String category, String fabric, String color, String size,
			Unit unit, String price, String stock) {
		Item i = new Item();
		i.setSku(sku);
		i.setName(name);
		i.setCategory(category);
		i.setFabricType(fabric);
		i.setColor(color);
		i.setSize(size);
		i.setUnit(unit);
		i.setPrice(new BigDecimal(price));
		i.setStock(new BigDecimal(stock));
		i.setLowStockThreshold(unit == Unit.METER ? new BigDecimal("15") : new BigDecimal("5"));
		items.save(i);
	}

	private static String randomPassword() {
		String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
		SecureRandom random = new SecureRandom();
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 12; i++) {
			sb.append(chars.charAt(random.nextInt(chars.length())));
		}
		return sb.toString();
	}
}
