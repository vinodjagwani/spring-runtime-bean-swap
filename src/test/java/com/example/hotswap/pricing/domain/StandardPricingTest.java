package com.example.hotswap.pricing.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StandardPricingTest {

    private final StandardPricing pricing = new StandardPricing();

    @Test
    @DisplayName("charges the original price and names itself in the quote")
    void testQuoteKeepsOriginalPrice() {
        final PriceQuote quote = pricing.quote(new BigDecimal("100.00"));

        assertThat(quote.strategy()).isEqualTo("standard");
        assertThat(quote.price()).isEqualByComparingTo("100.00");
    }
}
