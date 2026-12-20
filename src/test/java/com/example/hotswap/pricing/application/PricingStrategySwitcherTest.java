package com.example.hotswap.pricing.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.hotswap.pricing.domain.BlackFridayPricing;
import com.example.hotswap.pricing.domain.PriceQuote;
import com.example.hotswap.pricing.domain.PricingPolicy;
import com.example.hotswap.pricing.domain.StandardPricing;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.aop.target.HotSwappableTargetSource;

class PricingStrategySwitcherTest {

    private static final BigDecimal PRICE = new BigDecimal("100.00");

    private final StandardPricing standard = new StandardPricing();
    private final BlackFridayPricing blackFriday = new BlackFridayPricing();
    private final HotSwappableTargetSource targetSource = new HotSwappableTargetSource(standard);
    private final PricingPolicy heldByCaller = aProxyOver(targetSource);
    private final PricingStrategySwitcher switcher = new PricingStrategySwitcher(targetSource, new PricingStrategies(standard, blackFriday));

    @Test
    @DisplayName("the proxy a caller already holds returns a new strategy and price after switching")
    void testSwitchChangesQuote() {
        final PriceQuote before = heldByCaller.quote(PRICE);

        switcher.switchTo("blackfriday");
        final PriceQuote after = heldByCaller.quote(PRICE);

        assertThat(before).isEqualTo(new PriceQuote("standard", PRICE));
        assertThat(after.strategy()).isEqualTo("blackfriday");
        assertThat(after.price()).isEqualByComparingTo("70.00");
    }

    @Test
    @DisplayName("switching ignores case and can go back to standard")
    void testSwitchBack() {
        switcher.switchTo("BlackFriday");
        switcher.switchTo("standard");

        assertThat(heldByCaller.quote(PRICE).strategy()).isEqualTo("standard");
    }

    @Test
    @DisplayName("an unknown strategy is rejected and the active one stays")
    void testUnknownStrategy() {
        assertThatThrownBy(() -> switcher.switchTo("nope"))
                .isInstanceOf(UnknownStrategyException.class)
                .hasMessageContaining("nope");

        assertThat(heldByCaller.quote(PRICE).strategy()).isEqualTo("standard");
    }

    private PricingPolicy aProxyOver(final HotSwappableTargetSource source) {
        final ProxyFactory factory = new ProxyFactory();
        factory.setTargetSource(source);
        factory.addInterface(PricingPolicy.class);
        return (PricingPolicy) factory.getProxy();
    }
}
