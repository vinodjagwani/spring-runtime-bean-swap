package com.example.hotswap.pricing.domain;

import java.math.BigDecimal;

/**
 * What callers use. The injected bean of this type is a proxy, so it is a plain interface:
 * a JDK proxy cannot implement a sealed interface such as {@link PricingStrategy}.
 */
public interface PricingPolicy {

    PriceQuote quote(BigDecimal originalPrice);
}
