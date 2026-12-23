package com.fabricstore.FabricStore;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DatabaseUrlTests {

	@AfterEach
	void clear() {
		System.clearProperty("spring.datasource.url");
		System.clearProperty("spring.datasource.username");
		System.clearProperty("spring.datasource.password");
	}

	@Test
	void convertsNeonStyleAddress() {
		FabricStoreApplication.applyDatabaseUrl(
				"postgresql://shop_owner:p%40ss%3Aword@ep-cool-1.ap-southeast-1.aws.neon.tech/neondb?sslmode=require&channel_binding=require");
		assertEquals("jdbc:postgresql://ep-cool-1.ap-southeast-1.aws.neon.tech/neondb?sslmode=require",
				System.getProperty("spring.datasource.url"));
		assertEquals("shop_owner", System.getProperty("spring.datasource.username"));
		assertEquals("p@ss:word", System.getProperty("spring.datasource.password"));
	}

	@Test
	void addsPortAndSslWhenMissing() {
		FabricStoreApplication.applyDatabaseUrl("postgres://u:pw@db.example.com:5433/store");
		assertEquals("jdbc:postgresql://db.example.com:5433/store?sslmode=require", System.getProperty("spring.datasource.url"));
	}

	@Test
	void leavesJdbcAddressAlone() {
		FabricStoreApplication.applyDatabaseUrl("jdbc:h2:mem:x");
		assertNull(System.getProperty("spring.datasource.url"));
	}
}
