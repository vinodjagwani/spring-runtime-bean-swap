package com.example.hotswap.pricing.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.hotswap.pricing.domain.BlackFridayPricing;
import com.example.hotswap.pricing.domain.StandardPricing;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PricingStrategiesTest {

    private final StandardPricing standard = new StandardPricing();
    private final BlackFridayPricing blackFriday = new BlackFridayPricing();
    private final PricingStrategies strategies = new PricingStrategies(standard, blackFriday);

    @Test
    @DisplayName("finds each strategy by name, ignoring case")
    void testFindsByName() {
        assertThat(strategies.byName("standard")).isSameAs(standard);
        assertThat(strategies.byName("BlackFriday")).isSameAs(blackFriday);
    }

    @Test
    @DisplayName("rejects an unknown name")
    void testRejectsUnknownName() {
        assertThatThrownBy(() -> strategies.byName("nope"))
                .isInstanceOf(UnknownStrategyException.class)
                .hasMessageContaining("nope");
    }
}
