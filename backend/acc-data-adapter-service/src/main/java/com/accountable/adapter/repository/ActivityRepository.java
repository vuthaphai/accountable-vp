package com.accountable.adapter.repository;

import com.accountable.adapter.entity.Activity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface ActivityRepository extends ReactiveCrudRepository<Activity, Long> {
	@Query("SELECT * FROM activities WHERE (contact_id = :contactId OR deal_id = :dealId) ORDER BY occurred_at DESC")
	Flux<Activity> timeline(Long contactId, Long dealId);

	@Query("SELECT * FROM activities WHERE follow_up_date IS NOT NULL AND done = FALSE ORDER BY follow_up_date")
	Flux<Activity> openFollowUps();
}
