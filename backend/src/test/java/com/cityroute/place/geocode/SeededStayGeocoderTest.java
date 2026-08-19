package com.cityroute.place.geocode;

import com.cityroute.place.domain.City;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SeededStayGeocoderTest {

    private final StayGeocoder geocoder = new SeededStayGeocoder();

    @Test
    void listsNamedHotelsForACity() {
        assertThat(geocoder.search(City.PRAGUE, "")).extracting(StayHit::name)
                .contains("Hotel Paris Prague", "Augustine Hotel")
                .doesNotContain("Charles Bridge", "Old Town Square");
    }

    @Test
    void filtersHotelsByTypedName() {
        assertThat(geocoder.search(City.DUBLIN, "merrion")).extracting(StayHit::name)
                .containsExactly("The Merrion Hotel");
        assertThat(geocoder.search(City.KYOTO, "granvia")).extracting(StayHit::name)
                .containsExactly("Hotel Granvia Kyoto");
        assertThat(geocoder.search(City.AMSTERDAM, "hilton")).isEmpty();
    }
}
