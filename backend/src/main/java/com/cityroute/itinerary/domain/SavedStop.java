package com.cityroute.itinerary.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import java.time.Instant;

@Entity
@Table(name = "itinerary_stops")
@Getter
@Setter
@NoArgsConstructor
public class SavedStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "itinerary_id")
    private SavedItinerary itinerary;

    @Column(name = "day_index", nullable = false)
    private int dayIndex;

    @Column(nullable = false)
    private int seq;

    @Column(name = "candidate_id", nullable = false, length = 40)
    private String candidateId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false)
    private double lat;

    @Column(nullable = false)
    private double lng;

    @Column(name = "arrive_at", nullable = false)
    private Instant arriveAt;

    @Column(name = "depart_at", nullable = false)
    private Instant departAt;

    @Column(name = "walk_minutes", nullable = false)
    private int walkMinutes;

    @Column(name = "wait_minutes", nullable = false)
    private int waitMinutes;

    @Column(name = "stay_minutes", nullable = false)
    private int stayMinutes;

    @Column(length = 30)
    private String category;

    @Column(name = "travel_mode", nullable = false, length = 20)
    private String travelMode = "WALK";

    @Column(length = 1000)
    private String description;

    @Column(name = "include_reason", length = 40)
    private String includeReason;

    @Column(name = "include_detail", length = 400)
    private String includeDetail;
}
