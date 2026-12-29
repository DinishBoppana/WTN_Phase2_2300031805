package com.upms.user.service;

import com.upms.common.enums.Role;
import com.upms.common.event.DomainEvent;
import com.upms.common.event.KafkaTopics;
import com.upms.user.entity.AuditLog;
import com.upms.user.entity.UserRecord;
import com.upms.user.repository.AuditLogRepository;
import com.upms.user.repository.UserRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class UserEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(UserEventConsumer.class);
    private final UserRecordRepository userRepo;
    private final AuditLogRepository auditRepo;

    public UserEventConsumer(UserRecordRepository userRepo, AuditLogRepository auditRepo) {
        this.userRepo = userRepo;
        this.auditRepo = auditRepo;
    }

    @KafkaListener(topics = KafkaTopics.USER_REGISTERED, groupId = "user-service-group")
    public void onUserRegistered(DomainEvent event) {
        try {
            Map<String, Object> p = event.getPayload();
            if (p == null) return;
            String email = String.valueOf(p.get("email")).toLowerCase();
            if (userRepo.findByEmailIgnoreCase(email).isPresent()) {
                return; // Idempotent check
            }
            UserRecord u = new UserRecord();
            Object uid = p.get("userId");
            if (uid instanceof Number n) u.setAuthUserId(n.longValue());
            u.setEmail(email);
            u.setFullName(String.valueOf(p.getOrDefault("fullName", email)));
            u.setRole(Role.valueOf(String.valueOf(p.getOrDefault("role", "STUDENT"))));
            u.setDepartment(String.valueOf(p.getOrDefault("department", "")));
            u.setPhone(String.valueOf(p.getOrDefault("phone", "")));
            u.setActive(true);
            userRepo.save(u);
            auditRepo.save(AuditLog.of(email, u.getRole().name(), "user-service",
                    "USER_SYNCED", "Synced registered user from Kafka event " + event.getEventId()));
            log.info("Synced user-registered event for {}", email);
        } catch (Exception ex) {
            log.error("Failed processing user-registered event: {}", ex.getMessage());
        }
    }
}
