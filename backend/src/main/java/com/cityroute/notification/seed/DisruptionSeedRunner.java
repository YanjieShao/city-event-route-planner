package com.cityroute.notification.seed;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.notification.domain.Disruption;
import com.cityroute.notification.impact.DisruptionType;
import com.cityroute.notification.repository.DisruptionRepository;
import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@Order(3)
public class DisruptionSeedRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DisruptionSeedRunner.class);

    private final RouteProperties properties;
    private final DisruptionRepository disruptions;

    public DisruptionSeedRunner(RouteProperties properties, DisruptionRepository disruptions) {
        this.properties = properties;
        this.disruptions = disruptions;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.seed().enabled()) {
            return;
        }
        saveOrRefresh(incident(City.DUBLIN, "temple-bar-works", DisruptionType.ROAD_CLOSURE, Area.TEMPLE_BAR,
                "Temple Bar street works",
                "Dame Street to Fleet Street is closed. Detours add about 20 minutes on foot.",
                20));
        saveOrRefresh(incident(City.DUBLIN, "luas-green-line", DisruptionType.TRANSIT, Area.GRAFTON,
                "Luas Green Line suspended",
                "St Stephen's Green to Parnell is not running. Riders lose a fallback; about 15 extra minutes.",
                15));
        saveOrRefresh(incident(City.DUBLIN, "atlantic-rain", DisruptionType.WEATHER, null,
                "Heavy Atlantic rain",
                "City-wide rain slows outdoor walking and parks. Allow about 10 extra minutes.",
                10));
        saveOrRefresh(incident(City.AMSTERDAM, "gracht-works", DisruptionType.ROAD_CLOSURE, Area.CANAL_RING,
                "Canal-belt street works",
                "Herengracht paving is narrowed. Detours add about 12 minutes on foot.",
                12));
        saveOrRefresh(incident(City.AMSTERDAM, "gvb-tram", DisruptionType.TRANSIT, Area.CENTRUM,
                "GVB tram disruption around Dam",
                "Trams through Centrum are skipped. Riders lose a fallback; about 14 extra minutes.",
                14));
        saveOrRefresh(incident(City.AMSTERDAM, "north-sea-rain", DisruptionType.WEATHER, null,
                "North Sea rain",
                "City-wide rain slows canal-side walks and terraces. Allow about 10 extra minutes.",
                10));
        saveOrRefresh(incident(City.PRAGUE, "tram-9", DisruptionType.TRANSIT, Area.OLD_TOWN,
                "Tram 9 diverted",
                "The Old Town tram stop is skipped. Riders lose a fallback; about 10 extra minutes.",
                10));
        saveOrRefresh(incident(City.PRAGUE, "charles-bridge-works", DisruptionType.ROAD_CLOSURE, Area.LESSER_TOWN,
                "Charles Bridge approach works",
                "Malá Strana access is narrowed. Detours add about 18 minutes on foot.",
                18));
        saveOrRefresh(incident(City.PRAGUE, "vltava-rain", DisruptionType.WEATHER, null,
                "Vltava valley rain",
                "City-wide rain slows squares and riverside paths. Allow about 10 extra minutes.",
                10));
        saveOrRefresh(incident(City.KYOTO, "tsuyu-rain", DisruptionType.WEATHER, null,
                "Tsuyu rain",
                "City-wide rain slows Higashiyama temple approaches. Allow about 15 extra minutes.",
                15));
        saveOrRefresh(incident(City.KYOTO, "higashiyama-bus", DisruptionType.TRANSIT, Area.HIGASHIYAMA,
                "Higashiyama city-bus delay",
                "Buses up to Kiyomizu-dera are bunched. Riders lose a fallback; about 12 extra minutes.",
                12));
        saveOrRefresh(incident(City.KYOTO, "gion-works", DisruptionType.ROAD_CLOSURE, Area.GION,
                "Shijo Gion street works",
                "Shijo is narrowed through Gion. Detours add about 16 minutes on foot.",
                16));
        log.info("Disruption catalogue has {} rows", disruptions.count());
    }

    private void saveOrRefresh(Disruption row) {
        disruptions.findByPublicKey(row.getPublicKey()).ifPresentOrElse(existing -> {
            existing.setCity(row.getCity());
            existing.setType(row.getType());
            existing.setArea(row.getArea());
            existing.setTitle(row.getTitle());
            existing.setDetail(row.getDetail());
            existing.setExtraWalkMinutes(row.getExtraWalkMinutes());
            disruptions.save(existing);
        }, () -> disruptions.save(row));
    }

    private static Disruption incident(City city,
                                       String key,
                                       DisruptionType type,
                                       Area area,
                                       String title,
                                       String detail,
                                       int extraWalk) {
        Disruption row = new Disruption();
        row.setPublicKey(key);
        row.setCity(city);
        row.setType(type);
        row.setArea(area);
        row.setTitle(title);
        row.setDetail(detail);
        row.setExtraWalkMinutes(extraWalk);
        row.setStartsAt(Instant.parse("2026-01-01T00:00:00Z"));
        row.setEndsAt(Instant.parse("2027-12-31T23:59:00Z"));
        return row;
    }
}
