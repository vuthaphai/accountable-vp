package com.accountable.adapter.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("activities")
public record Activity(
		@Id Long id,
		String type,
		@Column("contact_id") Long contactId,
		@Column("deal_id") Long dealId,
		String description,
		@Column("occurred_at") LocalDateTime occurredAt,
		@Column("follow_up_date") LocalDate followUpDate,
		Boolean done) {}
