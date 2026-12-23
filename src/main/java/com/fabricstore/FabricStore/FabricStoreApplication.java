package com.fabricstore.FabricStore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
public class FabricStoreApplication {

	public static void main(String[] args) {
		applyDatabaseUrl(System.getenv("DATABASE_URL"));
		SpringApplication.run(FabricStoreApplication.class, args);
	}

	/**
	 * Cloud databases (Neon, Render, SnapDeploy add-ons...) give an address like
	 * postgresql://user:password@host/dbname?sslmode=require. Spring needs a jdbc: address with
	 * the user and password separately, so convert it here. A jdbc: address is left as it is.
	 */
	static void applyDatabaseUrl(String url) {
		if (url == null || !(url.startsWith("postgres://") || url.startsWith("postgresql://"))) {
			return;
		}
		URI uri = URI.create(url);
		StringBuilder jdbc = new StringBuilder("jdbc:postgresql://").append(uri.getHost());
		if (uri.getPort() > 0) {
			jdbc.append(':').append(uri.getPort());
		}
		jdbc.append(uri.getRawPath());
		List<String> params = new ArrayList<>();
		if (uri.getRawQuery() != null) {
			for (String p : uri.getRawQuery().split("&")) {
				// pgjdbc spells this channelBinding; the libpq name is not understood
				if (!p.isBlank() && !p.startsWith("channel_binding=")) {
					params.add(p);
				}
			}
		}
		if (params.stream().noneMatch(p -> p.startsWith("sslmode="))) {
			params.add("sslmode=require");
		}
		jdbc.append('?').append(String.join("&", params));
		System.setProperty("spring.datasource.url", jdbc.toString());
		String userInfo = uri.getRawUserInfo();
		if (userInfo != null) {
			int colon = userInfo.indexOf(':');
			String user = colon >= 0 ? userInfo.substring(0, colon) : userInfo;
			System.setProperty("spring.datasource.username", URLDecoder.decode(user, StandardCharsets.UTF_8));
			if (colon >= 0) {
				System.setProperty("spring.datasource.password",
						URLDecoder.decode(userInfo.substring(colon + 1), StandardCharsets.UTF_8));
			}
		}
	}

}
