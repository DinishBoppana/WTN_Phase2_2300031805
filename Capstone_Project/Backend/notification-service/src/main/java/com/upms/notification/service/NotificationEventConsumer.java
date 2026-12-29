package com.upms.notification.service;

import com.upms.common.event.DomainEvent;
import com.upms.common.event.KafkaTopics;
import com.upms.notification.entity.Notification;
import com.upms.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NotificationEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(NotificationEventConsumer.class);
    private final NotificationRepository repo;

    public NotificationEventConsumer(NotificationRepository repo) {
        this.repo = repo;
    }

    @KafkaListener(topics = {
            KafkaTopics.USER_REGISTERED,
            KafkaTopics.COMPANY_APPROVED,
            KafkaTopics.PLACEMENT_DRIVE_PUBLISHED,
            KafkaTopics.APPLICATION_SUBMITTED,
            KafkaTopics.APPLICATION_STATUS_UPDATED,
            KafkaTopics.INTERVIEW_SCHEDULED,
            KafkaTopics.STUDENT_SELECTED,
            KafkaTopics.STUDENT_REJECTED,
            KafkaTopics.NOTIFICATION_REQUESTED
    }, groupId = "notification-service-group")
    public void handleEvent(DomainEvent event) {
        try {
            if (event == null || event.getEventId() == null) return;
            if (repo.existsBySourceEventId(event.getEventId())) {
                return; // Idempotent event deduplication
            }
            Map<String, Object> p = event.getPayload() != null ? event.getPayload() : Map.of();
            switch (event.getEventType()) {
                case "USER_REGISTERED" -> create(event.getEventId(), String.valueOf(p.get("email")),
                        "Welcome to University Placement Management System",
                        "Your account has been created successfully. Complete your profile to get started.", "SYSTEM");
                case "COMPANY_APPROVED" -> create(event.getEventId(), String.valueOf(p.get("recruiterEmail")),
                        "Company Approved: " + p.get("companyName"),
                        "Your company profile has been verified and approved by the Placement Cell.", "SYSTEM");
                case "PLACEMENT_DRIVE_PUBLISHED" -> create(event.getEventId(), "ALL",
                        "New Drive Published: " + p.get("companyName"),
                        p.get("title") + " — Package: " + p.get("packageLpa") + " LPA. Check your eligibility now!", "DRIVE");
                case "APPLICATION_SUBMITTED" -> create(event.getEventId(), String.valueOf(p.get("studentEmail")),
                        "Application Confirmed: " + p.get("companyName"),
                        "Your application for " + p.get("driveTitle") + " has been submitted successfully.", "APPLICATION");
                case "APPLICATION_STATUS_UPDATED" -> create(event.getEventId(), String.valueOf(p.get("studentEmail")),
                        "Application Update: " + p.get("companyName"),
                        "Your status for " + p.get("driveTitle") + " moved from " + p.get("oldStatus") + " to " + p.get("newStatus") + ".", "APPLICATION");
                case "INTERVIEW_SCHEDULED" -> create(event.getEventId(), String.valueOf(p.get("studentEmail")),
                        "Interview Scheduled: " + p.get("companyName"),
                        p.get("roundName") + " scheduled at " + p.get("scheduledAt") + " (" + p.get("mode") + ").", "INTERVIEW");
                case "STUDENT_SELECTED" -> create(event.getEventId(), String.valueOf(p.get("studentEmail")),
                        "Congratulations! Selected at " + p.get("companyName"),
                        "You have been selected for " + p.get("driveTitle") + ". Package: " + p.get("packageLpa") + " LPA.", "SELECTION");
                case "STUDENT_REJECTED" -> create(event.getEventId(), String.valueOf(p.get("studentEmail")),
                        "Drive Update: " + p.get("companyName"),
                        "Thank you for interviewing for " + p.get("driveTitle") + ". We encourage you to apply for upcoming drives.", "APPLICATION");
                case "NOTIFICATION_REQUESTED" -> create(event.getEventId(), String.valueOf(p.get("recipientEmail")),
                        String.valueOf(p.getOrDefault("title", "Notification")),
                        String.valueOf(p.getOrDefault("message", "")),
                        String.valueOf(p.getOrDefault("category", "GENERAL")));
                default -> log.debug("Ignored event type {}", event.getEventType());
            }
        } catch (Exception ex) {
            log.error("Failed processing notification event {}: {}", event.getEventType(), ex.getMessage());
        }
    }

    private void create(String eventId, String recipient, String title, String message, String category) {
        Notification n = new Notification();
        n.setSourceEventId(eventId);
        n.setRecipientEmail(recipient.toLowerCase().equals("all") ? "ALL" : recipient.toLowerCase());
        n.setTitle(title);
        n.setMessage(message);
        n.setCategory(category);
        n.setChannel("BOTH");
        n.setDeliveryStatus("DELIVERED");
        repo.save(n);
        log.info("Dispatched notification [{}] to {} (email logged in dev mode)", category, recipient);
    }
}
