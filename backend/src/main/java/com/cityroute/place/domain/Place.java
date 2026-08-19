package com.cityroute.place.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Entity
@Table(name = "places")
@Getter
@Setter
@NoArgsConstructor
public class Place {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private City city = City.DUBLIN;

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

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(name = "admission_eur", precision = 8, scale = 2)
    private BigDecimal admissionEur;

    @Column(nullable = false)
    private boolean free;

    @Column(name = "stay_minutes", nullable = false)
    private int stayMinutes;

    @Column(nullable = false)
    private int priority;

    @Column(name = "osm_id", length = 32)
    private String osmId;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "place_opening_hours", joinColumns = @JoinColumn(name = "place_id"))
    private Set<DailyHours> openingHours = new HashSet<>();

    public Place(String name,
                 PlaceCategory category,
                 Area area,
                 double lat,
                 double lng,
                 String description,
                 BigDecimal admissionEur,
                 boolean free,
                 int stayMinutes,
                 int priority) {
        this.name = name;
        this.category = category;
        this.area = area;
        this.lat = lat;
        this.lng = lng;
        this.description = description;
        this.admissionEur = admissionEur;
        this.free = free;
        this.stayMinutes = stayMinutes;
        this.priority = priority;
    }

    public String catalogId() {
        return "place:" + id;
    }

    public String locationKey() {
        return "place:" + id;
    }

    public Optional<DailyHours> hoursOn(LocalDate date) {
        int iso = date.getDayOfWeek().getValue();
        return openingHours.stream().filter(hours -> hours.dayOfWeek() == iso).findFirst();
    }

    public boolean openOn(LocalDate date) {
        return hoursOn(date).isPresent();
    }

    public void everyday(LocalTime open, LocalTime close) {
        openingHours.clear();
        for (DayOfWeek day : DayOfWeek.values()) {
            openingHours.add(new DailyHours(day.getValue(), open, close));
        }
    }

    public void weekdaysExcept(Set<DayOfWeek> closed, LocalTime open, LocalTime close) {
        openingHours.clear();
        for (DayOfWeek day : DayOfWeek.values()) {
            if (!closed.contains(day)) {
                openingHours.add(new DailyHours(day.getValue(), open, close));
            }
        }
    }

    public void putHours(DayOfWeek day, LocalTime open, LocalTime close) {
        openingHours.removeIf(hours -> hours.dayOfWeek() == day.getValue());
        openingHours.add(new DailyHours(day.getValue(), open, close));
    }
}
