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

@Entity
@Table(name = "itinerary_skips")
@Getter
@Setter
@NoArgsConstructor
public class SavedSkip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "itinerary_id")
    private SavedItinerary itinerary;

    @Column(name = "candidate_id", nullable = false, length = 40)
    private String candidateId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 40)
    private String category;

    @Column(nullable = false, length = 40)
    private String reason;

    @Column(nullable = false, length = 500)
    private String detail;
}
