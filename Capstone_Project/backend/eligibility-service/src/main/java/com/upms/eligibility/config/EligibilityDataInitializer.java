package com.upms.eligibility.config;

import com.upms.eligibility.entity.EligibilityCriteria;
import com.upms.eligibility.repository.EligibilityCriteriaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class EligibilityDataInitializer implements CommandLineRunner {
    private final EligibilityCriteriaRepository repo;
    private final boolean seedEnabled;

    public EligibilityDataInitializer(EligibilityCriteriaRepository repo,
                                      @Value("${upms.seed.enabled:true}") boolean seedEnabled) {
        this.repo = repo;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled || repo.count() > 0) return;
        seed(1L, "Software Engineer — Platform Core", 7.5, "CSE,IT,AIDS", 2027, 0, 75.0, 75.0, "Java,Spring Boot,SQL", false);
        seed(2L, "Cloud Infrastructure Engineer", 7.0, "CSE,IT,ECE,AIDS", 2027, 0, 70.0, 70.0, "Linux,Docker,Python", false);
        seed(3L, "Quantitative Analyst & Backend Developer", 8.0, "CSE,IT,AIDS", 2027, 0, 80.0, 80.0, "Python,Algorithms,SQL", false);
        seed(4L, "AI/ML Research Intern (PPO)", 8.5, "CSE,AIDS", 2027, 0, 85.0, 85.0, "Python,PyTorch", true);
    }

    private void seed(Long driveId, String title, double cgpa, String depts, int year, int backlogs,
                      double tenth, double twelfth, String skills, boolean allowPlaced) {
        EligibilityCriteria c = new EligibilityCriteria();
        c.setDriveId(driveId); c.setDriveTitle(title); c.setMinCgpa(cgpa);
        c.setAllowedDepartments(depts); c.setGraduationYear(year); c.setMaxBacklogs(backlogs);
        c.setMinTenthPercent(tenth); c.setMinTwelfthPercent(twelfth); c.setRequiredSkills(skills);
        c.setAllowAlreadyPlaced(allowPlaced);
        repo.save(c);
    }
}
