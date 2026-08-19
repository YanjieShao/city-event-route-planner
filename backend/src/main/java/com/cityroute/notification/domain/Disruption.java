package com.cityroute.notification.domain;

import com.cityroute.notification.impact.DisruptionFact;
import com.cityroute.notification.impact.DisruptionType;
import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "disruptions")
@Getter
@Setter
@NoArgsConstructor
public class Disruption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_key", nullable = false, unique = true, length = 64)
    private String publicKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private City city = City.DUBLIN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private DisruptionType type;

    @Enumerated(EnumType.STRING)
    @Column(length = 40)
    private Area area;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 500)
    private String detail;

    @Column(name = "extra_walk_minutes", nullable = false)
    private int extraWalkMinutes;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    public DisruptionFact toFact() {
        return new DisruptionFact(publicKey, type, city, area, startsAt, endsAt, extraWalkMinutes, title);
    }
}
