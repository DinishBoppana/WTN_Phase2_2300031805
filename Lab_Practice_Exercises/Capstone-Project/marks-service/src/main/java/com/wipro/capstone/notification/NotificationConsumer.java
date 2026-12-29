package com.wipro.capstone.notification;

import com.wipro.common.event.StudentRegisteredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {
    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    @KafkaListener(topics = "student-events", groupId = "notification-group")
    public void sendWelcomeNotification(StudentRegisteredEvent event) {
        log.info("NOTIFICATION -> Sending welcome email to {} ({}) for dept {}",
                event.getStudentName(), event.getEmail(), event.getDepartment());
    }
}
