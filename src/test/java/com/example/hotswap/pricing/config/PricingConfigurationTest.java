package com.example.hotswap.pricing.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.hotswap.pricing.application.PricingStrategies;
import com.example.hotswap.pricing.domain.BlackFridayPricing;
import com.example.hotswap.pricing.domain.PricingPolicy;
import com.example.hotswap.pricing.domain.StandardPricing;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class PricingConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(PricingConfiguration.class, PricingStrategies.class,
                    StandardPricing.class, BlackFridayPricing.class);

    @Test
    @DisplayName("starts with standard pricing when nothing is configured")
    void testDefaultsToStandard() {
        contextRunner.run(context -> assertThat(activeStrategyIn(context.getBean(PricingPolicy.class)))
                .isEqualTo("standard"));
    }

    @Test
    @DisplayName("starts with the strategy named in app.pricing.initial-strategy")
    void testStartsWithConfiguredStrategy() {
        contextRunner
                .withPropertyValues("app.pricing.initial-strategy=blackfriday")
                .run(context -> assertThat(activeStrategyIn(context.getBean(PricingPolicy.class)))
                        .isEqualTo("blackfriday"));
    }

    @Test
    @DisplayName("fails startup when the configured strategy does not exist")
    void testFailsOnUnknownStrategy() {
        contextRunner
                .withPropertyValues("app.pricing.initial-strategy=nope")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    @DisplayName("fails startup when the configured strategy is blank")
    void testFailsOnBlankStrategy() {
        contextRunner
                .withPropertyValues("app.pricing.initial-strategy= ")
                .run(context -> assertThat(context).hasFailed());
    }

    private String activeStrategyIn(final PricingPolicy policy) {
        return policy.quote(new BigDecimal("100.00")).strategy();
    }
}
