package com.cityroute.api;

import com.cityroute.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class AuthAndItineraryApiIT extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void registerLoginSaveAndRejectAnonymousSave() throws Exception {
        mvc.perform(post("/api/itineraries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Nope","plan":{"startAt":"2026-08-17T08:00:00Z","latestReturnAt":"2026-08-17T18:00:00Z"}}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"walker@example.com","password":"password123","displayName":"Walker"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());

        MvcResult login = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"walker@example.com","password":"password123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String token = extractToken(login.getResponse().getContentAsString());

        mvc.perform(post("/api/itineraries")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Grafton loop",
                                  "plan": {
                                    "startAt": "2026-08-17T08:00:00Z",
                                    "latestReturnAt": "2026-08-17T18:00:00Z",
                                    "candidateIds": []
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Grafton loop"))
                .andExpect(jsonPath("$.status").value("SAVED"))
                .andExpect(jsonPath("$.mode").value("PRIORITY_FIRST"));

        mvc.perform(get("/api/itineraries").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Grafton loop"));
    }

    private static String extractToken(String json) {
        String marker = "\"accessToken\":\"";
        int start = json.indexOf(marker) + marker.length();
        return json.substring(start, json.indexOf('"', start));
    }
}
