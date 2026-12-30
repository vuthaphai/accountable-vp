package com.accountable.backend;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

interface OrganizationRepository extends ReactiveCrudRepository<Organization, Long> {
	@Query("SELECT * FROM organizations WHERE LOWER(name) LIKE LOWER(CONCAT('%', :search, '%')) ORDER BY name")
	Flux<Organization> search(String search);
}

interface ContactRepository extends ReactiveCrudRepository<Contact, Long> {
	@Query("SELECT * FROM contacts WHERE LOWER(name) LIKE LOWER(CONCAT('%', :search, '%')) ORDER BY name")
	Flux<Contact> search(String search);

	@Query("SELECT * FROM contacts WHERE LOWER(status) = LOWER(:status) ORDER BY name")
	Flux<Contact> byStatus(String status);
}

interface DealRepository extends ReactiveCrudRepository<Deal, Long> {
	@Query("SELECT * FROM deals WHERE LOWER(name) LIKE LOWER(CONCAT('%', :search, '%')) ORDER BY pipeline_position")
	Flux<Deal> search(String search);

	@Query("SELECT * FROM deals WHERE LOWER(stage) = LOWER(:stage) ORDER BY pipeline_position")
	Flux<Deal> byStage(String stage);
}

interface ActivityRepository extends ReactiveCrudRepository<Activity, Long> {
	@Query("SELECT * FROM activities WHERE (contact_id = :contactId OR deal_id = :dealId) ORDER BY occurred_at DESC")
	Flux<Activity> timeline(Long contactId, Long dealId);

	@Query("SELECT * FROM activities WHERE follow_up_date IS NOT NULL AND done = FALSE ORDER BY follow_up_date")
	Flux<Activity> openFollowUps();
}

interface StageHistoryRepository extends ReactiveCrudRepository<StageHistory, Long> {
	@Query("SELECT * FROM stage_history WHERE deal_id = :dealId ORDER BY occurred_at DESC")
	Flux<StageHistory> byDeal(Long dealId);
}
