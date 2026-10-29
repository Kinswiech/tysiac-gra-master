package com.tysiac.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

//Automatyczne wypełnianie created_at / updated_at w encjach
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
