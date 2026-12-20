package com.example.hotswap.pricing.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

/** Charges 70% of the original price. */
@Component
public record BlackFridayPricing() implements PricingStrategy {

    private static final BigDecimal PRICE_FACTOR = new BigDecimal("0.70");
    private static final int MONEY_SCALE = 2;

    @Override
    public PriceQuote quote(final BigDecimal originalPrice) {
        return new PriceQuote(label(), discount(originalPrice));
    }

    private BigDecimal discount(final BigDecimal originalPrice) {
        return originalPrice.multiply(PRICE_FACTOR).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
