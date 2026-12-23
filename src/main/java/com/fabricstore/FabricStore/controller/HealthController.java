package com.fabricstore.FabricStore.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Answers 200 OK so the cloud host can tell the app is up. */
@RestController
public class HealthController {

	@GetMapping({ "/health", "/actuator/health" })
	public String health() {
		return "{\"status\":\"UP\"}";
	}

}
