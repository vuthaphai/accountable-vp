package com.accountable.adapter.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(ResourceNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	Mono<Map<String, Object>> handleNotFound(ResourceNotFoundException exception, ServerWebExchange exchange) {
		return Mono.just(Map.of(
				"status", 404,
				"error", "Not Found",
				"message", exception.getMessage(),
				"path", exchange.getRequest().getPath().value()));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	Mono<Map<String, Object>> handleBadRequest(IllegalArgumentException exception, ServerWebExchange exchange) {
		return Mono.just(Map.of(
				"status", 400,
				"error", "Bad Request",
				"message", exception.getMessage(),
				"path", exchange.getRequest().getPath().value()));
	}
}
