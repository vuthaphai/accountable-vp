package com.accountable.auth.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	@GetMapping("/health")
	public Mono<Map<String, Object>> health() {
		return Mono.just(Map.of("service", "acc-auth-service", "status", "ok"));
	}
}
