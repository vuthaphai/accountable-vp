package com.accountable.deal.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/deals")
public class DealController {
	private final WebClient adapter;

	public DealController(@Value("${services.adapter.url:http://acc-data-adapter-service:8085}") String adapterUrl) {
		this.adapter = WebClient.create(adapterUrl);
	}

	@GetMapping
	public Mono<Object> deals(@RequestParam(defaultValue = "") String search,
			@RequestParam(required = false) String stage) {
		return adapter.get().uri(uriBuilder -> {
			uriBuilder.path("/api/deals").queryParam("search", search);
			if (stage != null) uriBuilder.queryParam("stage", stage);
			return uriBuilder.build();
		}).retrieve().bodyToMono(Object.class);
	}

	@PostMapping("/{id}/move")
	public Mono<Object> move(@PathVariable Long id, @RequestBody Map<String, Object> body) {
		return adapter.post().uri("/api/deals/{id}/move", id).bodyValue(body)
				.retrieve().bodyToMono(Object.class);
	}
 
	@PostMapping
	public Mono<Object> create(@RequestBody Object body) {
		return adapter.post().uri("/api/deals").bodyValue(body).retrieve().bodyToMono(Object.class);
	}

	@PutMapping("/{id}")
	public Mono<Object> update(@PathVariable Long id, @RequestBody Object body) {
		return adapter.put().uri("/api/deals/{id}", id).bodyValue(body).retrieve().bodyToMono(Object.class);
	}

	@DeleteMapping("/{id}")
	public Mono<Object> delete(@PathVariable Long id) {
		return adapter.delete().uri("/api/deals/{id}", id).retrieve().bodyToMono(Object.class);
	}
}
