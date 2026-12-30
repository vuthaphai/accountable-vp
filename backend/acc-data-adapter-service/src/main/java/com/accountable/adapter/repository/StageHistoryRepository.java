package com.accountable.adapter.repository;

import com.accountable.adapter.entity.StageHistory;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface StageHistoryRepository extends ReactiveCrudRepository<StageHistory, Long> {
	@Query("SELECT * FROM stage_history WHERE deal_id = :dealId ORDER BY occurred_at DESC")
	Flux<StageHistory> byDeal(Long dealId);
}
