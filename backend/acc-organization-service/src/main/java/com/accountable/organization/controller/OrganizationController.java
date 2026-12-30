package com.accountable.organization.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {
	private final WebClient adapter;

	public OrganizationController(@Value("${services.adapter.url:http://acc-data-adapter-service:8085}") String adapterUrl) {
		this.adapter = WebClient.create(adapterUrl);
	}

	@GetMapping
	public Mono<Object> organizations(@RequestParam(defaultValue = "") String search) {
		return adapter.get().uri(uriBuilder -> uriBuilder.path("/api/organizations").queryParam("search", search).build())
				.retrieve().bodyToMono(Object.class);
	}

	@PostMapping
	public Mono<Object> create(@RequestBody Object body) {
		return adapter.post().uri("/api/organizations").bodyValue(body).retrieve().bodyToMono(Object.class);
	}

	@PutMapping("/{id}")
	public Mono<Object> update(@PathVariable Long id, @RequestBody Object body) {
		return adapter.put().uri("/api/organizations/{id}", id).bodyValue(body).retrieve().bodyToMono(Object.class);
	}

	@DeleteMapping("/{id}")
	public Mono<Object> delete(@PathVariable Long id) {
		return adapter.delete().uri("/api/organizations/{id}", id).retrieve().bodyToMono(Object.class);
	}
}
