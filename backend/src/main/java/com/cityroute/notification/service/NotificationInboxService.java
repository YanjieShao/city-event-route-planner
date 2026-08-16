package com.cityroute.notification.service;

import com.cityroute.common.error.BusinessException;
import com.cityroute.common.error.ErrorCode;
import com.cityroute.notification.domain.UserNotification;
import com.cityroute.notification.repository.UserNotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class NotificationInboxService {

    private final UserNotificationRepository notifications;
    private final Clock clock;

    public NotificationInboxService(UserNotificationRepository notifications, Clock clock) {
        this.notifications = notifications;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<UserNotification> list(Long userId) {
        return notifications.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return notifications.countByUserIdAndReadAtIsNull(userId);
    }

    @Transactional
    public UserNotification markRead(Long userId, Long id) {
        UserNotification row = notifications.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Notification not found"));
        if (row.getReadAt() == null) {
            row.setReadAt(Instant.now(clock));
        }
        return row;
    }
}
