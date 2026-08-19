package com.cityroute.notification.repository;

import com.cityroute.notification.domain.UserNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserNotificationRepository extends JpaRepository<UserNotification, Long> {

    List<UserNotification> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByUserIdAndReadAtIsNull(Long userId);

    boolean existsByDedupeKey(String dedupeKey);

    Optional<UserNotification> findByIdAndUserId(Long id, Long userId);

    void deleteByItineraryId(Long itineraryId);
}
