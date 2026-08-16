package com.cityroute.itinerary.repository;

import com.cityroute.itinerary.domain.SavedItinerary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SavedItineraryRepository extends JpaRepository<SavedItinerary, Long> {

    @Query("""
            SELECT DISTINCT i FROM SavedItinerary i
            LEFT JOIN FETCH i.stops
            WHERE i.user.id = :userId
            ORDER BY i.createdAt DESC
            """)
    List<SavedItinerary> findByUserIdWithStops(Long userId);

    @Query("""
            SELECT i FROM SavedItinerary i
            LEFT JOIN FETCH i.stops
            WHERE i.id = :id AND i.user.id = :userId
            """)
    Optional<SavedItinerary> findByIdAndUserId(Long id, Long userId);
}
