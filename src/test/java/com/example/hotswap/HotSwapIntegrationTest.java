package com.example.hotswap;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class HotSwapIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("the price changes after a switch with no restart, and switches back")
    void testPriceChangesAfterSwitch() throws Exception {
        requestPrice().andExpect(jsonPath("$.strategy").value("standard"))
                .andExpect(jsonPath("$.price").value(100.00));

        switchTo("blackfriday").andExpect(status().isNoContent());
        requestPrice().andExpect(jsonPath("$.strategy").value("blackfriday"))
                .andExpect(jsonPath("$.price").value(70.00));

        switchTo("standard").andExpect(status().isNoContent());
        requestPrice().andExpect(jsonPath("$.strategy").value("standard"));
    }

    private ResultActions requestPrice() throws Exception {
        return mockMvc.perform(get("/api/v1/prices")).andExpect(status().isOk());
    }

    private ResultActions switchTo(final String name) throws Exception {
        return mockMvc.perform(post("/api/v1/pricing/" + name));
    }
}
