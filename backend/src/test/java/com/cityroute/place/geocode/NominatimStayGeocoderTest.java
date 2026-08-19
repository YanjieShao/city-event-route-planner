package com.cityroute.place.geocode;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NominatimStayGeocoderTest {

    @Test
    void parsesHotelRowsAndShortensTheDisplayName() {
        String json = """
                [{"lat":"50.0875","lon":"14.4260","display_name":"Hotel Paris, Old Town, Prague, Czechia"},
                 {"lat":"x","lon":"14.4","display_name":"Broken"}]
                """;
        assertThat(NominatimStayGeocoder.parse(json))
                .containsExactly(new StayHit("Hotel Paris", 50.0875, 14.4260));
    }

    @Test
    void emptyPayloadIsEmpty() {
        assertThat(NominatimStayGeocoder.parse("[]")).isEmpty();
        assertThat(NominatimStayGeocoder.parse(null)).isEmpty();
    }
}
