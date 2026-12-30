package com.accountable.adapter.entity;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("stage_history")
public record StageHistory(
		@Id Long id,
		@Column("deal_id") Long dealId,
		String description,
		@Column("occurred_at") LocalDateTime occurredAt) {}
