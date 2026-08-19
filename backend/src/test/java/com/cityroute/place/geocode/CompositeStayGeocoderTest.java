package com.cityroute.place.geocode;

import com.cityroute.place.domain.City;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class CompositeStayGeocoderTest {

    @Test
    void skipsLiveLookupUntilTwoCharactersAreTyped() {
        AtomicInteger calls = new AtomicInteger();
        StayGeocoder lookup = (city, query) -> {
            calls.incrementAndGet();
            return List.of(new StayHit("Extra Hotel", 50.0, 14.0));
        };
        StayGeocoder composite = new CompositeStayGeocoder(new SeededStayGeocoder(), lookup);

        assertThat(composite.search(City.PRAGUE, "p")).extracting(StayHit::name)
                .contains("Hotel Paris Prague")
                .doesNotContain("Extra Hotel");
        assertThat(calls.get()).isZero();

        assertThat(composite.search(City.PRAGUE, "pa")).extracting(StayHit::name)
                .contains("Hotel Paris Prague", "Extra Hotel");
        assertThat(calls.get()).isEqualTo(1);
    }

    @Test
    void doesNotDuplicateASeededHotelFromTheLiveLookup() {
        StayGeocoder lookup = (city, query) -> List.of(
                new StayHit("Hotel Paris Prague", 50.0876, 14.4272));
        StayGeocoder composite = new CompositeStayGeocoder(new SeededStayGeocoder(), lookup);

        assertThat(composite.search(City.PRAGUE, "paris")).extracting(StayHit::name)
                .containsExactly("Hotel Paris Prague");
    }
}
