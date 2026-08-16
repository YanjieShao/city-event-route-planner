package com.cityroute.api;

import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.place.repository.PlaceRepository;
import com.cityroute.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class CatalogApiIT extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private PlaceRepository places;

    @Test
    void searchesAndPagesWithoutAuth() throws Exception {
        Place trinity = new Place("Trinity College", PlaceCategory.MUSEUM, Area.GRAFTON,
                53.3438, -6.2546, "Long Room", new BigDecimal("18.00"), false, 90, 5);
        trinity.everyday(LocalTime.of(9, 30), LocalTime.of(17, 0));
        Place park = new Place("St Stephen's Green", PlaceCategory.PARK, Area.ST_STEPHENS_GREEN,
                53.3382, -6.2591, "Park", BigDecimal.ZERO, true, 45, 3);
        park.everyday(LocalTime.of(7, 0), LocalTime.of(22, 0));
        places.save(trinity);
        places.save(park);

        mvc.perform(get("/api/catalog")
                        .param("q", "Trinity")
                        .param("category", "MUSEUM")
                        .param("sort", "name")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Trinity College"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }
}
