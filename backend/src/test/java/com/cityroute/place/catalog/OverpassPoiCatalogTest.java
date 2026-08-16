package com.cityroute.place.catalog;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OverpassPoiCatalogTest {

    @Test
    void parsesNamedTourismNodes() {
        String json = """
                {"elements":[{"type":"node","id":123,"lat":53.34,"lon":-6.26,"tags":{"name":"Fake Museum","tourism":"museum"}}]}
                """;
        List<PoiCatalog.ImportedPoi> pois = OverpassPoiCatalog.parse(json);
        assertThat(pois).singleElement().satisfies(poi -> {
            assertThat(poi.osmId()).isEqualTo("123");
            assertThat(poi.name()).isEqualTo("Fake Museum");
            assertThat(poi.categoryHint()).isEqualTo("museum");
        });
    }

    @Test
    void mapsTourismTagsOntoPlaceCategories() {
        assertThat(OsmImportRunner.mapCategory("museum")).isEqualTo(com.cityroute.place.domain.PlaceCategory.MUSEUM);
        assertThat(OsmImportRunner.mapCategory("gallery")).isEqualTo(com.cityroute.place.domain.PlaceCategory.GALLERY);
        assertThat(OsmImportRunner.mapCategory("attraction")).isEqualTo(com.cityroute.place.domain.PlaceCategory.LANDMARK);
    }
}
