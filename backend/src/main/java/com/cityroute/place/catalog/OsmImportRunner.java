package com.cityroute.place.catalog;

import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.place.repository.PlaceRepository;
import com.cityroute.plan.solver.StayDurations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;

@Component
@ConditionalOnBean(PoiCatalog.class)
@Order(3)
public class OsmImportRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(OsmImportRunner.class);

    private final PoiCatalog catalog;
    private final PlaceRepository places;

    public OsmImportRunner(PoiCatalog catalog, PlaceRepository places) {
        this.catalog = catalog;
        this.places = places;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int imported = 0;
        for (PoiCatalog.ImportedPoi poi : catalog.fetchDublinPois()) {
            if (places.existsByOsmId(poi.osmId()) || places.findByCityAndName(com.cityroute.place.domain.City.DUBLIN, poi.name()).isPresent()) {
                continue;
            }
            PlaceCategory category = mapCategory(poi.categoryHint());
            Place place = new Place(
                    poi.name(),
                    category,
                    Area.GRAFTON,
                    poi.lat(),
                    poi.lng(),
                    poi.description(),
                    BigDecimal.ZERO,
                    true,
                    (int) StayDurations.of(category).toMinutes(),
                    2);
            place.setOsmId(poi.osmId());
            place.setCity(com.cityroute.place.domain.City.DUBLIN);
            place.everyday(LocalTime.of(10, 0), LocalTime.of(17, 0));
            places.save(place);
            imported++;
        }
        log.info("OSM import added {} places", imported);
    }

    static PlaceCategory mapCategory(String hint) {
        if (hint == null) {
            return PlaceCategory.LANDMARK;
        }
        return switch (hint) {
            case "museum" -> PlaceCategory.MUSEUM;
            case "gallery" -> PlaceCategory.GALLERY;
            case "attraction", "artwork" -> PlaceCategory.LANDMARK;
            default -> PlaceCategory.LANDMARK;
        };
    }
}
