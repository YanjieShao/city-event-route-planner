package com.cityroute.api;

import com.cityroute.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class StayApiIT extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void unknownHotelNameIsEmptyEvenWhenSeededHotelsExist() throws Exception {
        mvc.perform(get("/api/stays").param("city", "PRAGUE").param("q", "hilton"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shortQueryStillMatchesSeededHotelNames() throws Exception {
        mvc.perform(get("/api/stays").param("city", "DUBLIN").param("q", "h"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("The Shelbourne")))
                .andExpect(jsonPath("$[*].name", hasItem("The Merrion Hotel")));
    }

    @Test
    void emptyQueryReturnsTheCityHotelList() throws Exception {
        mvc.perform(get("/api/stays").param("city", "PRAGUE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Hotel Paris Prague")))
                .andExpect(jsonPath("$[*].name", hasItem("Augustine Hotel")));
    }
}
