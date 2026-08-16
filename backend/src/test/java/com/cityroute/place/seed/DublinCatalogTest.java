package com.cityroute.place.seed;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DublinCatalogTest {

    @Test
    void hasEnoughStopsForADemoDayAndIncludesATooFarOutlier() {
        assertThat(DublinCatalog.places()).hasSizeGreaterThanOrEqualTo(40);
        assertThat(DublinCatalog.places()).extracting(place -> place.getName())
                .contains("Trinity College", "Guinness Storehouse", "Howth Harbour", "Kilmainham Gaol");
    }
}
