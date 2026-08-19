package com.cityroute.api;

import com.cityroute.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class StayApiIT extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void geocodeIsOffInTestsSoTheListIsEmpty() throws Exception {
        mvc.perform(get("/api/stays").param("city", "PRAGUE").param("q", "hilton"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void shortQueryIsEmptyWithoutCallingNominatim() throws Exception {
        mvc.perform(get("/api/stays").param("city", "DUBLIN").param("q", "h"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
