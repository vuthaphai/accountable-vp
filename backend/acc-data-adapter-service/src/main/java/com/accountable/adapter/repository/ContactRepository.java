package com.accountable.adapter.repository;

import com.accountable.adapter.entity.Contact;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface ContactRepository extends ReactiveCrudRepository<Contact, Long> {
	@Query("SELECT * FROM contacts WHERE LOWER(name) LIKE LOWER(CONCAT('%', :search, '%')) ORDER BY name")
	Flux<Contact> search(String search);

	@Query("SELECT * FROM contacts WHERE LOWER(status) = LOWER(:status) ORDER BY name")
	Flux<Contact> byStatus(String status);
}
