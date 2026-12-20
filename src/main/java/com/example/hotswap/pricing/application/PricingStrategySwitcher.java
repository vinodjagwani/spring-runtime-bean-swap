package com.example.hotswap.pricing.application;

import com.example.hotswap.pricing.domain.PricingStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.target.HotSwappableTargetSource;
import org.springframework.stereotype.Service;

/** Makes another strategy the active one. Affects this JVM only and is not persisted. */
@Service
public class PricingStrategySwitcher {

    private static final Logger log = LoggerFactory.getLogger(PricingStrategySwitcher.class);
    private static final String UNKNOWN_LABEL = "unknown";

    private final HotSwappableTargetSource targetSource;
    private final PricingStrategies strategies;

    public PricingStrategySwitcher(final HotSwappableTargetSource targetSource, final PricingStrategies strategies) {
        this.targetSource = targetSource;
        this.strategies = strategies;
    }

    public void switchTo(final String name) {
        final PricingStrategy next = strategies.byName(name);
        final Object previous = targetSource.swap(next);
        logSwitch(previous, next);
    }

    private void logSwitch(final Object previous, final PricingStrategy next) {
        final String previousLabel = previous instanceof PricingStrategy strategy ? strategy.label() : UNKNOWN_LABEL;
        log.info("Pricing strategy changed from {} to {}", previousLabel, next.label());
    }
}
