package com.cityroute.api;

import com.cityroute.notification.domain.Disruption;
import com.cityroute.notification.impact.DisruptionType;
import com.cityroute.notification.repository.DisruptionRepository;
import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.place.repository.PlaceRepository;
import com.cityroute.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class NotificationApiIT extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private PlaceRepository places;
    @Autowired
    private DisruptionRepository disruptions;

    @Test
    void savingATempleBarDaySendsAMockSmsAlert() throws Exception {
        Place palace = new Place("The Palace Bar", PlaceCategory.PUB, Area.TEMPLE_BAR,
                53.3456, -6.2635, "Pub", BigDecimal.ZERO, true, 45, 3);
        palace.everyday(LocalTime.of(10, 0), LocalTime.of(23, 0));
        palace = places.save(palace);

        Disruption works = new Disruption();
        works.setPublicKey("temple-bar-works");
        works.setType(DisruptionType.ROAD_CLOSURE);
        works.setArea(Area.TEMPLE_BAR);
        works.setTitle("Temple Bar street works");
        works.setDetail("Walking detour");
        works.setExtraWalkMinutes(20);
        works.setStartsAt(Instant.parse("2026-01-01T00:00:00Z"));
        works.setEndsAt(Instant.parse("2027-12-31T00:00:00Z"));
        disruptions.save(works);

        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"sms@example.com","password":"password123","displayName":"Sms"}
                                """))
                .andExpect(status().isCreated());
        MvcResult login = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"sms@example.com","password":"password123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String token = extractToken(login.getResponse().getContentAsString());

        MvcResult saved = mvc.perform(post("/api/itineraries")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Temple Bar loop",
                                  "plan": {
                                    "startAt": "2026-08-17T08:00:00Z",
                                    "latestReturnAt": "2026-08-17T18:00:00Z",
                                    "candidateIds": ["place:%d"]
                                  }
                                }
                                """.formatted(palace.getId())))
                .andExpect(status().isCreated())
                .andReturn();
        long tripId = extractId(saved.getResponse().getContentAsString());

        MvcResult inbox = mvc.perform(get("/api/notifications").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].channel").value("SMS"))
                .andExpect(jsonPath("$[0].type").value("ROAD_CLOSURE"))
                .andExpect(jsonPath("$[0].body").value(org.hamcrest.Matchers.containsString("20")))
                .andExpect(jsonPath("$[0].generatedBy").value("TEMPLATE"))
                .andReturn();

        long id = extractId(inbox.getResponse().getContentAsString());
        mvc.perform(get("/api/notifications/unread-count").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unread").value(1));
        mvc.perform(post("/api/notifications/" + id + "/read").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.readAt").isNotEmpty());

        mvc.perform(get("/api/disruptions").param("city", "DUBLIN").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].affectedTrips[0].id").value((int) tripId))
                .andExpect(jsonPath("$[0].affectedTrips[0].title").value("Temple Bar loop"));

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/itineraries/" + tripId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/notifications").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value((int) id))
                .andExpect(jsonPath("$[0].itineraryId").isEmpty());
    }

    @Test
    void cityNoticesArePublicAndFilterByCity() throws Exception {
        Disruption rain = new Disruption();
        rain.setPublicKey("vltava-rain-test");
        rain.setCity(City.PRAGUE);
        rain.setType(DisruptionType.WEATHER);
        rain.setTitle("Vltava valley rain");
        rain.setDetail("City-wide rain.");
        rain.setExtraWalkMinutes(10);
        rain.setStartsAt(Instant.parse("2026-01-01T00:00:00Z"));
        rain.setEndsAt(Instant.parse("2027-12-31T00:00:00Z"));
        disruptions.save(rain);

        mvc.perform(get("/api/disruptions").param("city", "PRAGUE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].city").value("PRAGUE"))
                .andExpect(jsonPath("$[0].title").value("Vltava valley rain"))
                .andExpect(jsonPath("$[0].affectedTrips").isEmpty());
    }

    private static String extractToken(String json) {
        String marker = "\"accessToken\":\"";
        int start = json.indexOf(marker) + marker.length();
        return json.substring(start, json.indexOf('"', start));
    }

    private static long extractId(String json) {
        String marker = "\"id\":";
        int start = json.indexOf(marker) + marker.length();
        String digits = json.substring(start, json.indexOf(',', start)).trim();
        return Long.parseLong(digits);
    }
}
