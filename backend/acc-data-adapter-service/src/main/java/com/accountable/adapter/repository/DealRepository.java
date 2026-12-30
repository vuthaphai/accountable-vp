package com.accountable.adapter.repository;

import com.accountable.adapter.entity.Deal;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface DealRepository extends ReactiveCrudRepository<Deal, Long> {
	@Query("SELECT * FROM deals WHERE LOWER(name) LIKE LOWER(CONCAT('%', :search, '%')) ORDER BY pipeline_position")
	Flux<Deal> search(String search);

	@Query("SELECT * FROM deals WHERE LOWER(stage) = LOWER(:stage) ORDER BY pipeline_position")
	Flux<Deal> byStage(String stage);
}
