package com.example.hotswap.pricing.application;

import com.example.hotswap.pricing.domain.BlackFridayPricing;
import com.example.hotswap.pricing.domain.PricingStrategy;
import com.example.hotswap.pricing.domain.StandardPricing;
import java.util.Locale;
import org.springframework.stereotype.Component;

/** Finds a pricing strategy by name. Used for the configured starting strategy and for runtime switches. */
@Component
public class PricingStrategies {

    private final StandardPricing standardPricing;
    private final BlackFridayPricing blackFridayPricing;

    public PricingStrategies(final StandardPricing standardPricing, final BlackFridayPricing blackFridayPricing) {
        this.standardPricing = standardPricing;
        this.blackFridayPricing = blackFridayPricing;
    }

    public PricingStrategy byName(final String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "standard" -> standardPricing;
            case "blackfriday" -> blackFridayPricing;
            default -> throw new UnknownStrategyException(name);
        };
    }
}
