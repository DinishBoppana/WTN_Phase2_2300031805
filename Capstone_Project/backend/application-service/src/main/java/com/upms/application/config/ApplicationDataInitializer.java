package com.upms.application.config;

import com.upms.application.entity.PlacementApplication;
import com.upms.application.repository.ApplicationRepository;
import com.upms.common.enums.ApplicationStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ApplicationDataInitializer implements CommandLineRunner {
    private final ApplicationRepository repo;
    private final boolean seedEnabled;

    public ApplicationDataInitializer(ApplicationRepository repo, @Value("${upms.seed.enabled:true}") boolean seedEnabled) {
        this.repo = repo;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled || repo.count() > 0) return;

        seed(1L, "Software Engineer — Platform Core", 1L, "TechCorp Global", 18.5,
                1L, "aarav.sharma@upms.edu", "Aarav Sharma", "CSE", 8.92, ApplicationStatus.INTERVIEW_SCHEDULED,
                "Cleared aptitude & technical test with strong scores.");
        seed(2L, "Cloud Infrastructure Engineer", 2L, "CloudScale Systems", 16.0,
                1L, "aarav.sharma@upms.edu", "Aarav Sharma", "CSE", 8.92, ApplicationStatus.UNDER_REVIEW,
                "Resume shortlisted for technical round.");
        seed(2L, "Cloud Infrastructure Engineer", 2L, "CloudScale Systems", 16.0,
                2L, "priya.patel@upms.edu", "Priya Patel", "IT", 8.45, ApplicationStatus.SELECTED,
                "Offer extended at 16.5 LPA.");
        seed(1L, "Software Engineer — Platform Core", 1L, "TechCorp Global", 18.5,
                4L, "diya.menon@upms.edu", "Diya Menon", "AIDS", 9.21, ApplicationStatus.SELECTED,
                "Selected with 22.0 LPA package.");
    }

    private void seed(Long driveId, String driveTitle, Long companyId, String companyName, double pkg,
                      Long studentId, String email, String name, String dept, double cgpa,
                      ApplicationStatus status, String remarks) {
        PlacementApplication a = new PlacementApplication();
        a.setDriveId(driveId); a.setDriveTitle(driveTitle); a.setCompanyId(companyId);
        a.setCompanyName(companyName); a.setPackageLpa(pkg); a.setStudentId(studentId);
        a.setStudentEmail(email); a.setStudentName(name); a.setDepartment(dept);
        a.setStudentCgpa(cgpa); a.setStatus(status); a.setRemarks(remarks);
        a.addHistory(null, ApplicationStatus.APPLIED, email, "Application submitted");
        if (status != ApplicationStatus.APPLIED) {
            a.addHistory(ApplicationStatus.APPLIED, status, "officer@upms.edu", remarks);
        }
        repo.save(a);
    }
}
