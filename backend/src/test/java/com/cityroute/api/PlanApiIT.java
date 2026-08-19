package com.cityroute.api;

import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.place.repository.PlaceRepository;
import com.cityroute.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class PlanApiIT extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private PlaceRepository places;

    @Test
    void plansAWalkableDayAnonymously() throws Exception {
        Place trinity = new Place("Trinity College", PlaceCategory.MUSEUM, Area.GRAFTON,
                53.3438, -6.2546, "Long Room", new BigDecimal("18.00"), false, 90, 5);
        trinity.everyday(LocalTime.of(9, 30), LocalTime.of(17, 0));
        Place green = new Place("St Stephen's Green", PlaceCategory.PARK, Area.ST_STEPHENS_GREEN,
                53.3382, -6.2591, "Park", BigDecimal.ZERO, true, 45, 3);
        green.everyday(LocalTime.of(7, 0), LocalTime.of(22, 0));
        trinity = places.save(trinity);
        green = places.save(green);

        mvc.perform(post("/api/plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "origin": {"lat": 53.3420, "lng": -6.2597},
                                  "startAt": "2026-08-17T08:00:00Z",
                                  "latestReturnAt": "2026-08-17T18:00:00Z",
                                  "candidateIds": ["place:%d", "place:%d"]
                                }
                                """.formatted(trinity.getId(), green.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(greaterThanOrEqualTo(30)))
                .andExpect(jsonPath("$.mode").value("PRIORITY_FIRST"))
                .andExpect(jsonPath("$.explanation").isNotEmpty())
                .andExpect(jsonPath("$.generatedBy").value("TEMPLATE"));
    }

    @Test
    void startAfterReturnIsConflictNotServerError() throws Exception {
        mvc.perform(post("/api/plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "startAt": "2026-08-17T18:00:00Z",
                                  "latestReturnAt": "2026-08-17T08:00:00Z",
                                  "candidateIds": []
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ITINERARY_INFEASIBLE"));
    }

    @Test
    void unknownVisitListIdsDoNotFailThePlan() throws Exception {
        Place green = new Place("St Stephen's Green", PlaceCategory.PARK, Area.ST_STEPHENS_GREEN,
                53.3382, -6.2591, "Park", BigDecimal.ZERO, true, 45, 3);
        green.everyday(LocalTime.of(7, 0), LocalTime.of(22, 0));
        green = places.save(green);

        mvc.perform(post("/api/plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "origin": {"lat": 53.3420, "lng": -6.2597},
                                  "startAt": "2026-08-17T08:00:00Z",
                                  "latestReturnAt": "2026-08-17T18:00:00Z",
                                  "mustSeeIds": ["place:%d", "event:24"],
                                  "candidateIds": ["place:%d", "event:24"]
                                }
                                """.formatted(green.getId(), green.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stops[0].candidateId").value("place:" + green.getId()));
    }

    @Test
    void echoesTheRequestedOptimizationMode() throws Exception {
        mvc.perform(post("/api/plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "startAt": "2026-08-17T08:00:00Z",
                                  "latestReturnAt": "2026-08-17T18:00:00Z",
                                  "candidateIds": [],
                                  "mode": "MAXIMUM_ATTRACTIONS"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("MAXIMUM_ATTRACTIONS"));
    }
}
