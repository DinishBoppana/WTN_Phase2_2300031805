package com.upms.company.config;

import com.upms.company.entity.Company;
import com.upms.company.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class CompanyDataInitializer implements CommandLineRunner {
    private final CompanyRepository repo;
    private final boolean seedEnabled;

    public CompanyDataInitializer(CompanyRepository repo, @Value("${upms.seed.enabled:true}") boolean seedEnabled) {
        this.repo = repo;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled || repo.count() > 0) return;
        seed("TechCorp Global", "Software & Cloud Engineering", "Bengaluru, India", "https://techcorp.example.com",
                "Global enterprise platform engineering company specializing in distributed systems and AI.",
                "Rohan Kulkarni", "recruiter@techcorp.com", "+91-9800000003", "10,000+", "APPROVED", 14, 3);
        seed("CloudScale Systems", "Cloud Infrastructure & DevOps", "Hyderabad, India", "https://cloudscale.example.io",
                "High-growth SaaS infrastructure leader building next-generation Kubernetes observability tooling.",
                "Ananya Verma", "recruiter@cloudscale.io", "+91-9800000004", "1,500+", "APPROVED", 9, 2);
        seed("FinNova Analytics", "FinTech & Quantitative Engineering", "Mumbai, India", "https://finnova.example.com",
                "Algorithmic payments, risk modeling, and enterprise banking technology solutions.",
                "Siddharth Rao", "talent@finnova.example.com", "+91-9800000005", "3,200+", "APPROVED", 6, 1);
        seed("AeroDynamics Robotics", "Robotics & Embedded Systems", "Pune, India", "https://aerorobotics.example.com",
                "Autonomous industrial drones, control firmware, and precision mechanical engineering.",
                "Meghna Kapoor", "hr@aerorobotics.example.com", "+91-9800000006", "850+", "PENDING", 0, 0);
    }

    private void seed(String name, String industry, String location, String website, String desc,
                      String rName, String rEmail, String rPhone, String size, String status, int hires, int drives) {
        Company c = new Company();
        c.setName(name);
        c.setIndustry(industry);
        c.setLocation(location);
        c.setWebsite(website);
        c.setDescription(desc);
        c.setRecruiterName(rName);
        c.setRecruiterEmail(rEmail);
        c.setRecruiterPhone(rPhone);
        c.setCompanySize(size);
        c.setApprovalStatus(status);
        if ("APPROVED".equals(status)) {
            c.setApprovedBy("officer@upms.edu");
            c.setApprovedAt(Instant.now());
        }
        c.setTotalHires(hires);
        c.setDrivesConducted(drives);
        repo.save(c);
    }
}
