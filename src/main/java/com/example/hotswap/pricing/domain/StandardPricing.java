package com.example.hotswap.pricing.domain;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public record StandardPricing() implements PricingStrategy {

    @Override
    public PriceQuote quote(final BigDecimal originalPrice) {
        return new PriceQuote(label(), originalPrice);
    }
}
