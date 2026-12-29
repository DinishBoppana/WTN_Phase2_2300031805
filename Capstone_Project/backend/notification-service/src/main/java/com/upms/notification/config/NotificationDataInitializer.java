package com.upms.notification.config;

import com.upms.notification.entity.Notification;
import com.upms.notification.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class NotificationDataInitializer implements CommandLineRunner {
    private final NotificationRepository repo;
    private final boolean seedEnabled;

    public NotificationDataInitializer(NotificationRepository repo, @Value("${upms.seed.enabled:true}") boolean seedEnabled) {
        this.repo = repo;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled || repo.count() > 0) return;
        seed("ALL", "Placement Season 2026–2027 Open",
                "Campus placement drives for the 2027 graduating batch are now live. Ensure your academic details and resume are up to date.", "SYSTEM");
        seed("aarav.sharma@upms.edu", "Interview Scheduled: TechCorp Global",
                "Your Technical Interview Round 1 for Software Engineer — Platform Core is scheduled online. Check your Interviews tab for the meeting link.", "INTERVIEW");
        seed("aarav.sharma@upms.edu", "Test Results Published",
                "Congratulations! You passed both the Aptitude (88/100) and Technical (91.5/100) assessments for TechCorp Global.", "TEST_RESULT");
        seed("priya.patel@upms.edu", "Congratulations! Selected at CloudScale Systems",
                "Final selection result published: Cloud Infrastructure Engineer at 16.5 LPA.", "SELECTION");
    }

    private void seed(String recipient, String title, String message, String category) {
        Notification n = new Notification();
        n.setRecipientEmail(recipient); n.setTitle(title); n.setMessage(message);
        n.setCategory(category); n.setChannel("BOTH"); n.setDeliveryStatus("DELIVERED");
        repo.save(n);
    }
}
