package com.finora.notification.web;

import com.finora.notification.NotificationCategory;
import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        NotificationCategory category,
        String title,
        String message,
        Instant createdAt,
        Instant readAt,
        boolean read) {}