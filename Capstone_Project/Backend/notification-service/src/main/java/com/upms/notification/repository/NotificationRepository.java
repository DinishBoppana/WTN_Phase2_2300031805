package com.upms.notification.repository;

import com.upms.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientEmailIgnoreCaseOrRecipientEmailIgnoreCaseOrderByCreatedAtDesc(String email, String broadcast);
    long countByRecipientEmailIgnoreCaseAndReadFlagFalse(String email);
    boolean existsBySourceEventId(String sourceEventId);
}
