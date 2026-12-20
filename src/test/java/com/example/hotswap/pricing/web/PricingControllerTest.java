package com.example.hotswap.pricing.web;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.hotswap.pricing.application.PricingStrategySwitcher;
import com.example.hotswap.pricing.application.UnknownStrategyException;
import com.example.hotswap.pricing.domain.PriceQuote;
import com.example.hotswap.pricing.domain.PricingPolicy;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PricingController.class)
class PricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PricingPolicy pricingPolicy;

    @MockitoBean
    private PricingStrategySwitcher switcher;

    @Test
    @DisplayName("returns a quote, using 100.00 when no base price is given")
    void testQuoteWithDefaultBase() throws Exception {
        when(pricingPolicy.quote(new BigDecimal("100.00"))).thenReturn(aQuote("standard", "100.00"));

        mockMvc.perform(get("/api/v1/prices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.strategy").value("standard"))
                .andExpect(jsonPath("$.price").value(100.00));
    }

    @Test
    @DisplayName("rejects a negative base price with a problem+json 400")
    void testRejectsNegativeBase() throws Exception {
        mockMvc.perform(get("/api/v1/prices").param("base", "-5"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        verifyNoInteractions(pricingPolicy);
    }

    @Test
    @DisplayName("switching returns 204 and passes the strategy name on")
    void testSwitchStrategy() throws Exception {
        mockMvc.perform(post("/api/v1/pricing/blackfriday"))
                .andExpect(status().isNoContent());

        verify(switcher).switchTo("blackfriday");
    }

    @Test
    @DisplayName("an unknown strategy gives a problem+json 400")
    void testUnknownStrategy() throws Exception {
        doThrow(new UnknownStrategyException("nope")).when(switcher).switchTo("nope");

        mockMvc.perform(post("/api/v1/pricing/nope"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Unknown pricing strategy: nope"));
    }

    private PriceQuote aQuote(final String strategy, final String price) {
        return new PriceQuote(strategy, new BigDecimal(price));
    }
}
