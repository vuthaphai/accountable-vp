package com.accountable.adapter.entity;

import java.math.BigDecimal;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("organizations")
public record Organization(@Id Long id, String name, String website, String industry, String notes) {}
