package com.cityroute.notification.web;

import com.cityroute.notification.domain.UserNotification;
import com.cityroute.notification.service.NotificationInboxService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationInboxService inbox;

    public NotificationController(NotificationInboxService inbox) {
        this.inbox = inbox;
    }

    @GetMapping
    public List<NotificationJson> list(@AuthenticationPrincipal Jwt jwt) {
        return inbox.list(userId(jwt)).stream().map(NotificationJson::from).toList();
    }

    @GetMapping("/unread-count")
    public UnreadCount unread(@AuthenticationPrincipal Jwt jwt) {
        return new UnreadCount(inbox.unreadCount(userId(jwt)));
    }

    @PostMapping("/{id}/read")
    public NotificationJson read(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return NotificationJson.from(inbox.markRead(userId(jwt), id));
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    public record UnreadCount(long unread) {
    }

    public record NotificationJson(
            Long id,
            Long itineraryId,
            String type,
            String channel,
            String title,
            String body,
            String generatedBy,
            Instant readAt,
            Instant createdAt
    ) {
        static NotificationJson from(UserNotification row) {
            return new NotificationJson(
                    row.getId(),
                    row.getItineraryId(),
                    row.getType(),
                    row.getChannel(),
                    row.getTitle(),
                    row.getBody(),
                    row.getGeneratedBy(),
                    row.getReadAt(),
                    row.getCreatedAt());
        }
    }
}
