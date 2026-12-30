package com.accountable.adapter.repository;

import com.accountable.adapter.entity.Organization;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface OrganizationRepository extends ReactiveCrudRepository<Organization, Long> {
	@Query("SELECT * FROM organizations WHERE LOWER(name) LIKE LOWER(CONCAT('%', :search, '%')) ORDER BY name")
	Flux<Organization> search(String search);
}
