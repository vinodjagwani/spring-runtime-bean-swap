package com.example.hotswap.pricing.web;

import com.example.hotswap.pricing.application.PricingStrategySwitcher;
import com.example.hotswap.pricing.domain.PriceQuote;
import com.example.hotswap.pricing.domain.PricingPolicy;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
class PricingController {

    private final PricingPolicy pricingPolicy;
    private final PricingStrategySwitcher switcher;

    PricingController(final PricingPolicy pricingPolicy, final PricingStrategySwitcher switcher) {
        this.pricingPolicy = pricingPolicy;
        this.switcher = switcher;
    }

    @GetMapping("/prices")
    PriceQuote getPrice(@RequestParam(defaultValue = "100.00") @Positive @Digits(integer = 12, fraction = 2)
                        final BigDecimal base) {
        return pricingPolicy.quote(base);
    }

    @PostMapping("/pricing/{strategy}")
    ResponseEntity<Void> switchStrategy(@PathVariable final String strategy) {
        switcher.switchTo(strategy);
        return ResponseEntity.noContent().build();
    }
}
