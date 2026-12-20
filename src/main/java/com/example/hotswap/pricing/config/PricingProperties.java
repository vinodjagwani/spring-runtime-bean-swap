package com.example.hotswap.pricing.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/** {@code initialStrategy} is the strategy active at startup: standard or blackfriday. */
@Validated
@ConfigurationProperties("app.pricing")
public record PricingProperties(@NotBlank @DefaultValue("standard") String initialStrategy) {
}
