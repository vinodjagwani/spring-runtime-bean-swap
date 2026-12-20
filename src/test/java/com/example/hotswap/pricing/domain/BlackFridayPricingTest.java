package com.example.hotswap.pricing.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BlackFridayPricingTest {

    private final BlackFridayPricing pricing = new BlackFridayPricing();

    @ParameterizedTest(name = "{0} becomes {1}")
    @CsvSource({
            "100.00, 70.00",
            "19.99, 13.99",
            "0.05, 0.04",
            "0.01, 0.01"
    })
    @DisplayName("charges 70% of the original price, rounded half-up to two decimals")
    void testQuoteAppliesDiscount(final String originalPrice, final String expectedPrice) {
        final PriceQuote quote = pricing.quote(new BigDecimal(originalPrice));

        assertThat(quote.strategy()).isEqualTo("blackfriday");
        assertThat(quote.price()).isEqualTo(new BigDecimal(expectedPrice));
    }
}
