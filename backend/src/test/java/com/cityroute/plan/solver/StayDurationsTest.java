package com.cityroute.plan.solver;

import com.cityroute.place.domain.PlaceCategory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StayDurationsTest {

    @Test
    void usesTheDocumentedDefaults() {
        assertThat(StayDurations.of(PlaceCategory.LANDMARK).toMinutes()).isEqualTo(45);
        assertThat(StayDurations.of(PlaceCategory.PARK).toMinutes()).isEqualTo(45);
        assertThat(StayDurations.of(PlaceCategory.MUSEUM).toMinutes()).isEqualTo(90);
        assertThat(StayDurations.of(PlaceCategory.GALLERY).toMinutes()).isEqualTo(90);
        assertThat(StayDurations.of(PlaceCategory.EXHIBITION).toMinutes()).isEqualTo(60);
        assertThat(StayDurations.of(PlaceCategory.CAFE).toMinutes()).isEqualTo(30);
        assertThat(StayDurations.of(PlaceCategory.FOOD).toMinutes()).isEqualTo(30);
        assertThat(StayDurations.of(PlaceCategory.PUB).toMinutes()).isEqualTo(45);
        assertThat(StayDurations.of(PlaceCategory.EVENT).toMinutes()).isEqualTo(60);
    }
}
