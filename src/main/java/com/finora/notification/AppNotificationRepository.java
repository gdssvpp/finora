package com.finora.notification;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface AppNotificationRepository
        extends PagingAndSortingRepository<AppNotification, UUID>, CrudRepository<AppNotification, UUID> {

    Page<AppNotification> findByRecipientUserIdOrderByCreatedAtDesc(UUID recipientUserId, Pageable pageable);
}