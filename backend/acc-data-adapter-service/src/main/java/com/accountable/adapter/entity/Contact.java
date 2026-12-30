package com.accountable.adapter.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("contacts")
public record Contact(
		@Id Long id,
		String name,
		String email,
		String phone,
		@Column("job_title") String jobTitle,
		@Column("organization_id") Long organizationId,
		String status) {}
