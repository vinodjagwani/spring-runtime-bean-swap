package com.example.hotswap.pricing.domain;

/** The closed set of strategies. No default branch: adding one makes this switch fail to compile. */
public sealed interface PricingStrategy extends PricingPolicy permits StandardPricing, BlackFridayPricing {

    default String label() {
        return switch (this) {
            case StandardPricing _ -> "standard";
            case BlackFridayPricing _ -> "blackfriday";
        };
    }
}
