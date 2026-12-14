package com.finora.notification;

import com.finora.shared.api.error.ResourceNotFoundException;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationInboxService {

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 50;

    private final AppNotificationRepository appNotificationRepository;
    private final Clock clock;

    public NotificationInboxService(AppNotificationRepository appNotificationRepository, Clock clock) {
        this.appNotificationRepository = appNotificationRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Page<AppNotification> listForUser(UUID userId, int page, int size) {
        return appNotificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(
                userId, pageable(page, size));
    }

    @Transactional
    public AppNotification markRead(UUID userId, UUID notificationId) {
        AppNotification notification = appNotificationRepository
                .findById(notificationId)
                .orElseThrow(ResourceNotFoundException::new);
        if (!notification.getRecipientUserId().equals(userId)) {
            throw new AccessDeniedException("Cannot access another user's notification");
        }
        notification.markRead(Instant.now(clock));
        return appNotificationRepository.save(notification);
    }

    private static Pageable pageable(int page, int size) {
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);
        return PageRequest.of(safePage, safeSize);
    }
}