package com.accountable.bff.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class BffController {
	private final WebClient auth;
	private final WebClient dashboard;
	private final WebClient deals;
	private final WebClient organizations;
	private final WebClient adapter;

	public BffController(
			@Value("${services.auth.url:http://acc-auth-service:8081}") String authUrl,
			@Value("${services.dashboard.url:http://acc-dashboard-service:8083}") String dashboardUrl,
			@Value("${services.deal.url:http://acc-deal-service:8084}") String dealUrl,
			@Value("${services.organization.url:http://acc-organization-service:8086}") String organizationUrl,
			@Value("${services.adapter.url:http://acc-data-adapter-service:8085}") String adapterUrl) {
		this.auth = WebClient.create(authUrl);
		this.dashboard = WebClient.create(dashboardUrl);
		this.deals = WebClient.create(dealUrl);
		this.organizations = WebClient.create(organizationUrl);
		this.adapter = WebClient.create(adapterUrl);
	}

	@GetMapping("/dashboard")
	public Mono<Object> dashboard() {
		return dashboard.get().uri("/api/dashboard").retrieve().bodyToMono(Object.class);
	}

	@GetMapping("/organizations")
	public Mono<Object> organizations(@RequestParam(defaultValue = "") String search) {
		return organizations.get().uri(uriBuilder -> uriBuilder.path("/api/organizations").queryParam("search", search).build())
				.retrieve().bodyToMono(Object.class);
	}

	@PostMapping("/organizations")
	public Mono<Object> createOrganization(@RequestBody Object body) {
		return organizations.post().uri("/api/organizations").bodyValue(body).retrieve().bodyToMono(Object.class);
	}

	@PutMapping("/organizations/{id}")
	public Mono<Object> updateOrganization(@PathVariable Long id, @RequestBody Object body) {
		return organizations.put().uri("/api/organizations/{id}", id).bodyValue(body).retrieve().bodyToMono(Object.class);
	}

	@DeleteMapping("/organizations/{id}")
	public Mono<Object> deleteOrganization(@PathVariable Long id) {
		return organizations.delete().uri("/api/organizations/{id}", id).retrieve().bodyToMono(Object.class);
	}

	@GetMapping("/deals")
	public Mono<Object> deals(@RequestParam(defaultValue = "") String search,
			@RequestParam(required = false) String stage) {
		return deals.get().uri(uriBuilder -> {
			uriBuilder.path("/api/deals").queryParam("search", search);
			if (stage != null) uriBuilder.queryParam("stage", stage);
			return uriBuilder.build();
		}).retrieve().bodyToMono(Object.class);
	}

	@PostMapping("/deals/{id}/move")
	public Mono<Object> moveDeal(@PathVariable Long id, @RequestBody Map<String, Object> body) {
		return deals.post().uri("/api/deals/{id}/move", id).bodyValue(body)
				.retrieve().bodyToMono(Object.class);
	}

	@GetMapping("/contacts")
	public Mono<Object> contacts(@RequestParam(defaultValue = "") String search,
			@RequestParam(required = false) String status) {
		return adapter.get().uri(uriBuilder -> {
			uriBuilder.path("/api/contacts").queryParam("search", search);
			if (status != null) uriBuilder.queryParam("status", status);
			return uriBuilder.build();
		}).retrieve().bodyToMono(Object.class);
	}

	@GetMapping("/follow-ups")
	public Mono<Object> followUps() {
		return adapter.get().uri("/api/follow-ups").retrieve().bodyToMono(Object.class);
	}

	@GetMapping("/activities")
	public Mono<Object> activities(@RequestParam(required = false) Long contactId,
			@RequestParam(required = false) Long dealId) {
		return adapter.get().uri(uriBuilder -> {
			uriBuilder.path("/api/activities");
			if (contactId != null) uriBuilder.queryParam("contactId", contactId);
			if (dealId != null) uriBuilder.queryParam("dealId", dealId);
			return uriBuilder.build();
		}).retrieve().bodyToMono(Object.class);
	}

	@RequestMapping("/auth/**")
	public Mono<Object> auth(ServerWebExchange exchange) {
		return auth.method(exchange.getRequest().getMethod()).uri(exchange.getRequest().getURI().getPath())
				.headers(headers -> headers.addAll(exchange.getRequest().getHeaders()))
				.retrieve().bodyToMono(Object.class);
	}
}
