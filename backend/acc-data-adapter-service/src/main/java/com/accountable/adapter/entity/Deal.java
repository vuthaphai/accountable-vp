package com.accountable.adapter.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("deals")
public record Deal(
		@Id Long id,
		String name,
		@Column("organization_id") Long organizationId,
		@Column("main_contact_id") Long mainContactId,
		String stage,
		@Column("value_usd") BigDecimal valueUsd,
		Integer probability,
		@Column("expected_close_date") LocalDate expectedCloseDate,
		@Column("actual_close_date") LocalDate actualCloseDate,
		@Column("pipeline_position") Integer pipelinePosition) {}
