package com.cityroute.place.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Entity
@Table(name = "event_occurrences")
@Getter
@Setter
@NoArgsConstructor
public class EventOccurrence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private Place place;

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private PlaceCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Area area;

    @Column(nullable = false)
    private double lat;

    @Column(nullable = false)
    private double lng;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @Column(name = "stay_minutes", nullable = false)
    private int stayMinutes;

    @Column(name = "admission_eur", precision = 8, scale = 2)
    private BigDecimal admissionEur;

    @Column(nullable = false)
    private boolean free;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private int priority;

    public EventOccurrence(Place place,
                           String name,
                           PlaceCategory category,
                           Area area,
                           double lat,
                           double lng,
                           Instant startsAt,
                           Instant endsAt,
                           int stayMinutes,
                           BigDecimal admissionEur,
                           boolean free,
                           String description,
                           int priority) {
        this.place = place;
        this.name = name;
        this.category = category;
        this.area = area;
        this.lat = lat;
        this.lng = lng;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.stayMinutes = stayMinutes;
        this.admissionEur = admissionEur;
        this.free = free;
        this.description = description;
        this.priority = priority;
    }

    public String catalogId() {
        return "event:" + id;
    }

    public String locationKey() {
        if (place != null && place.getId() != null) {
            return "place:" + place.getId();
        }
        return "geo:" + lat + "," + lng;
    }

    public boolean occursOn(LocalDate date, ZoneId zone) {
        return LocalDate.ofInstant(startsAt, zone).equals(date);
    }
}
