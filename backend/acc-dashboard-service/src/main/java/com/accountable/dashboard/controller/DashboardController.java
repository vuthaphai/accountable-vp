package com.accountable.dashboard.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
public class DashboardController {
	private final WebClient adapter;

	public DashboardController(@Value("${services.adapter.url:http://acc-data-adapter-service:8085}") String adapterUrl) {
		this.adapter = WebClient.create(adapterUrl);
	}

	@GetMapping("/dashboard")
	public Mono<Object> dashboard() {
		return adapter.get().uri("/api/dashboard").retrieve().bodyToMono(Object.class);
	}
}
