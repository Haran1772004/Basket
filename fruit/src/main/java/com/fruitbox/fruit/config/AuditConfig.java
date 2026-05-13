package com.fruitbox.fruit.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * JPA Audit Configuration
 * 
 * Automatically tracks:
 * - createdAt: When entity was created
 * - updatedAt: When entity was last updated
 * - createdBy: Who created the entity
 * - updatedBy: Who last updated the entity
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class AuditConfig {

    /**
     * Provides the current user (auditor) from SecurityContext
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            try {
                return Optional.of(
                    SecurityContextHolder.getContext().getAuthentication().getName()
                );
            } catch (Exception e) {
                return Optional.of("SYSTEM");
            }
        };
    }
}
