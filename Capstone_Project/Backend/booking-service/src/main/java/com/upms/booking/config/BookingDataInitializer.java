package com.upms.booking.config;

import com.upms.booking.entity.InterviewSlot;
import com.upms.booking.repository.InterviewSlotRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class BookingDataInitializer implements CommandLineRunner {
    private final InterviewSlotRepository repo;
    private final boolean seedEnabled;

    public BookingDataInitializer(InterviewSlotRepository repo, @Value("${upms.seed.enabled:true}") boolean seedEnabled) {
        this.repo = repo;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled || repo.count() > 0) return;
        seed(1L, "Software Engineer — Platform Core", "TechCorp Global", LocalDateTime.now().plusDays(4).withHour(10).withMinute(0), 5, "Placement Block — Room 301");
        seed(1L, "Software Engineer — Platform Core", "TechCorp Global", LocalDateTime.now().plusDays(4).withHour(14).withMinute(0), 5, "Online — Zoom Room A");
        seed(2L, "Cloud Infrastructure Engineer", "CloudScale Systems", LocalDateTime.now().plusDays(6).withHour(11).withMinute(0), 4, "Online — Google Meet");
    }

    private void seed(Long driveId, String title, String company, LocalDateTime time, int cap, String venue) {
        InterviewSlot s = new InterviewSlot();
        s.setDriveId(driveId); s.setDriveTitle(title); s.setCompanyName(company);
        s.setSlotTime(time.withSecond(0).withNano(0)); s.setCapacity(cap); s.setVenueOrLink(venue);
        repo.save(s);
    }
}
