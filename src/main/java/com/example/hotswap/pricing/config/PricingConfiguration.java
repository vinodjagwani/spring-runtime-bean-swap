package com.example.hotswap.pricing.config;

import com.example.hotswap.pricing.application.PricingStrategies;
import com.example.hotswap.pricing.domain.PricingPolicy;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.aop.target.HotSwappableTargetSource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(PricingProperties.class)
class PricingConfiguration {

    /** Holds the strategy that is active right now. Starts as the one named in app.pricing.initial-strategy. */
    @Bean
    HotSwappableTargetSource pricingTargetSource(final PricingStrategies strategies,
                                                 final PricingProperties properties) {
        return new HotSwappableTargetSource(strategies.byName(properties.initialStrategy()));
    }

    /** The bean callers inject. Primary because the strategy beans are PricingPolicy too. */
    @Bean
    @Primary
    PricingPolicy activePricing(final HotSwappableTargetSource pricingTargetSource) {
        return proxyFor(pricingTargetSource);
    }

    private PricingPolicy proxyFor(final HotSwappableTargetSource targetSource) {
        final ProxyFactory factory = new ProxyFactory();
        factory.setTargetSource(targetSource);
        factory.addInterface(PricingPolicy.class);
        return (PricingPolicy) factory.getProxy();
    }
}
