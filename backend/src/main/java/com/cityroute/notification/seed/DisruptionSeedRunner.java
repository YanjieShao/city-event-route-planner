package com.cityroute.notification.seed;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.notification.domain.Disruption;
import com.cityroute.notification.impact.DisruptionType;
import com.cityroute.notification.repository.DisruptionRepository;
import com.cityroute.place.domain.Area;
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
        if (!properties.seed().enabled() || disruptions.count() > 0) {
            return;
        }
        disruptions.save(incident("temple-bar-works", DisruptionType.ROAD_CLOSURE, Area.TEMPLE_BAR,
                "Temple Bar street works",
                "Dame Street to Fleet Street is closed to through traffic; walking detours add time.",
                20));
        disruptions.save(incident("luas-green-line", DisruptionType.TRANSIT, Area.GRAFTON,
                "Luas Green Line suspended",
                "St Stephen's Green to Parnell is not running. Walkers near Grafton Street lose a fallback.",
                15));
        disruptions.save(incident("atlantic-rain", DisruptionType.WEATHER, null,
                "Heavy Atlantic rain",
                "City-wide rain slows walking and may close outdoor parks earlier.",
                10));
        log.info("Seeded {} Dublin disruptions", disruptions.count());
    }

    private static Disruption incident(String key,
                                       DisruptionType type,
                                       Area area,
                                       String title,
                                       String detail,
                                       int extraWalk) {
        Disruption row = new Disruption();
        row.setPublicKey(key);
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
