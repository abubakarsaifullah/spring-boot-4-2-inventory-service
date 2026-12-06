package com.example.inventory.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Import settings. Since Spring Boot 4.2, {@code @DefaultValue} resolves
 * property placeholders during binding, so a default can follow another
 * property instead of repeating a literal. Always give the placeholder its
 * own fallback: an unresolvable placeholder is bound as literal text.
 */
@Validated
@ConfigurationProperties("inventory")
public record InventoryProperties(
        @DefaultValue("${spring.application.name:inventory-service}") @NotBlank String importSource,
        @DefaultValue("500") @Min(1) @Max(5000) int maxBatchSize) {
}
