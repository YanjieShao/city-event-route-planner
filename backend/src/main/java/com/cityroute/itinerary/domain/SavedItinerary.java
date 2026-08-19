package com.cityroute.itinerary.domain;

import com.cityroute.auth.domain.UserAccount;
import com.cityroute.place.domain.City;
import com.cityroute.plan.solver.OptimizationMode;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "itineraries")
@Getter
@Setter
@NoArgsConstructor
public class SavedItinerary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private UserAccount user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private City city = City.DUBLIN;

    @Column(nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItineraryStatus status = ItineraryStatus.SAVED;

    @Column(name = "origin_lat", nullable = false)
    private double originLat;

    @Column(name = "origin_lng", nullable = false)
    private double originLng;

    @Column(name = "origin_name", length = 200)
    private String originName;

    @Column(name = "start_at", nullable = false)
    private Instant startAt;

    @Column(name = "latest_return_at", nullable = false)
    private Instant latestReturnAt;

    @Column(name = "day_count", nullable = false)
    private int dayCount = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "optimization_mode", nullable = false, length = 32)
    private OptimizationMode optimizationMode = OptimizationMode.PRIORITY_FIRST;

    @Column(nullable = false)
    private int score;

    @Column(name = "walk_minutes", nullable = false)
    private int walkMinutes;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "generated_by", length = 20)
    private String generatedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "itinerary", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("seq ASC")
    private List<SavedStop> stops = new ArrayList<>();

    @OneToMany(mappedBy = "itinerary", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SavedSkip> skips = new ArrayList<>();
}
