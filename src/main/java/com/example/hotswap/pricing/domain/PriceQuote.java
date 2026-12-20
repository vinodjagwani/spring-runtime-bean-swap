package com.example.hotswap.pricing.domain;

import java.math.BigDecimal;

/** Strategy name and price from one call, so the two always match even if a swap happens meanwhile. */
public record PriceQuote(String strategy, BigDecimal price) {
}
