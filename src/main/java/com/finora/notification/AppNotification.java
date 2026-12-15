package com.finora.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "app_notification")
public class AppNotification {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @Column(name = "recipient_user_id", nullable = false, length = 36)
    private UUID recipientUserId;

    @Column(name = "household_id", length = 36)
    private UUID householdId;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 32)
    private NotificationCategory category;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "message", nullable = false, length = 1000)
    private String message;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "read_at")
    private Instant readAt;

    protected AppNotification() {}

    public static AppNotification create(
            UUID recipientUserId,
            UUID householdId,
            NotificationCategory category,
            String title,
            String message,
            Instant createdAt) {
        AppNotification notification = new AppNotification();
        notification.id = UUID.randomUUID();
        notification.recipientUserId = recipientUserId;
        notification.householdId = householdId;
        notification.category = category;
        notification.title = title;
        notification.message = message;
        notification.createdAt = createdAt;
        return notification;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRecipientUserId() {
        return recipientUserId;
    }

    public UUID getHouseholdId() {
        return householdId;
    }

    public NotificationCategory getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public boolean isRead() {
        return readAt != null;
    }

    void markRead(Instant readAt) {
        if (this.readAt == null) {
            this.readAt = readAt;
        }
    }
}