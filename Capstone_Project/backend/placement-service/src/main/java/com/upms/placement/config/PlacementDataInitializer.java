package com.upms.placement.config;

import com.upms.placement.entity.InterviewSchedule;
import com.upms.placement.entity.PlacementDrive;
import com.upms.placement.entity.TestResult;
import com.upms.placement.repository.InterviewScheduleRepository;
import com.upms.placement.repository.PlacementDriveRepository;
import com.upms.placement.repository.TestResultRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class PlacementDataInitializer implements CommandLineRunner {
    private final PlacementDriveRepository driveRepo;
    private final TestResultRepository testRepo;
    private final InterviewScheduleRepository interviewRepo;
    private final boolean seedEnabled;

    public PlacementDataInitializer(PlacementDriveRepository driveRepo, TestResultRepository testRepo,
                                    InterviewScheduleRepository interviewRepo,
                                    @Value("${upms.seed.enabled:true}") boolean seedEnabled) {
        this.driveRepo = driveRepo;
        this.testRepo = testRepo;
        this.interviewRepo = interviewRepo;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled || driveRepo.count() > 0) return;

        PlacementDrive d1 = seedDrive(1L, "TechCorp Global", "Software Engineer — Platform Core",
                "Software Development Engineer", "Build resilient distributed microservices using Java 21, Spring Boot, Kafka, and Kubernetes.",
                18.5, "Bengaluru", "FULL_TIME", LocalDate.now().plusDays(20), LocalDate.now().plusDays(28),
                "PUBLISHED", 0.0, 12, "recruiter@techcorp.com");
        PlacementDrive d2 = seedDrive(2L, "CloudScale Systems", "Cloud Infrastructure Engineer",
                "DevOps / SRE Engineer", "Architect multi-region observability pipelines, Terraform automation, and container security.",
                16.0, "Hyderabad", "FULL_TIME", LocalDate.now().plusDays(15), LocalDate.now().plusDays(22),
                "PUBLISHED", 0.0, 8, "recruiter@cloudscale.io");
        PlacementDrive d3 = seedDrive(3L, "FinNova Analytics", "Quantitative Analyst & Backend Developer",
                "Associate Software Engineer", "Develop low-latency payment processing engines and real-time analytics dashboards.",
                14.0, "Mumbai", "FULL_TIME", LocalDate.now().plusDays(30), LocalDate.now().plusDays(40),
                "PUBLISHED", 0.0, 10, "talent@finnova.example.com");
        seedDrive(1L, "TechCorp Global", "AI/ML Research Intern (PPO)",
                "ML Engineering Intern", "Six-month research internship focused on LLM evaluation and vector search pipelines.",
                12.0, "Bengaluru / Hybrid", "INTERNSHIP", LocalDate.now().plusDays(12), LocalDate.now().plusDays(18),
                "DRAFT", 0.0, 5, "recruiter@techcorp.com");

        TestResult t1 = new TestResult();
        t1.setDriveId(d1.getId()); t1.setDriveTitle(d1.getTitle());
        t1.setStudentId(1L); t1.setStudentEmail("aarav.sharma@upms.edu"); t1.setStudentName("Aarav Sharma");
        t1.setTestType("APTITUDE"); t1.setScore(88.0); t1.setMaxScore(100.0); t1.setResultStatus("PASSED");
        t1.setRemarks("Strong analytical and quantitative reasoning"); t1.setEvaluatedBy("officer@upms.edu");
        testRepo.save(t1);

        TestResult t2 = new TestResult();
        t2.setDriveId(d1.getId()); t2.setDriveTitle(d1.getTitle());
        t2.setStudentId(1L); t2.setStudentEmail("aarav.sharma@upms.edu"); t2.setStudentName("Aarav Sharma");
        t2.setTestType("TECHNICAL"); t2.setScore(91.5); t2.setMaxScore(100.0); t2.setResultStatus("PASSED");
        t2.setRemarks("Excellent system design & DSA solutions"); t2.setEvaluatedBy("recruiter@techcorp.com");
        testRepo.save(t2);

        TestResult t3 = new TestResult();
        t3.setDriveId(d2.getId()); t3.setDriveTitle(d2.getTitle());
        t3.setStudentId(2L); t3.setStudentEmail("priya.patel@upms.edu"); t3.setStudentName("Priya Patel");
        t3.setTestType("TECHNICAL"); t3.setScore(84.0); t3.setMaxScore(100.0); t3.setResultStatus("PASSED");
        t3.setRemarks("Solid Kubernetes & Python proficiency"); t3.setEvaluatedBy("recruiter@cloudscale.io");
        testRepo.save(t3);

        InterviewSchedule iv1 = new InterviewSchedule();
        iv1.setDriveId(d1.getId()); iv1.setCompanyName(d1.getCompanyName()); iv1.setDriveTitle(d1.getTitle());
        iv1.setStudentId(1L); iv1.setStudentEmail("aarav.sharma@upms.edu"); iv1.setStudentName("Aarav Sharma");
        iv1.setRoundName("Technical Interview — Round 1");
        iv1.setScheduledAt(LocalDateTime.now().plusDays(3).withHour(10).withMinute(30).withSecond(0).withNano(0));
        iv1.setMode("ONLINE"); iv1.setLocationOrLink("https://meet.upms.edu/techcorp-r1-aarav");
        iv1.setInterviewerName("Rohan Kulkarni"); iv1.setStatus("SCHEDULED"); iv1.setOutcome("PENDING");
        interviewRepo.save(iv1);

        InterviewSchedule iv2 = new InterviewSchedule();
        iv2.setDriveId(d2.getId()); iv2.setCompanyName(d2.getCompanyName()); iv2.setDriveTitle(d2.getTitle());
        iv2.setStudentId(2L); iv2.setStudentEmail("priya.patel@upms.edu"); iv2.setStudentName("Priya Patel");
        iv2.setRoundName("Final HR Interview");
        iv2.setScheduledAt(LocalDateTime.now().minusDays(2).withHour(14).withMinute(0).withSecond(0).withNano(0));
        iv2.setMode("IN_PERSON"); iv2.setLocationOrLink("Placement Cell — Seminar Hall B");
        iv2.setInterviewerName("Ananya Verma"); iv2.setStatus("COMPLETED"); iv2.setOutcome("SELECTED");
        iv2.setFeedback("Strong culture fit and cloud architecture skills.");
        interviewRepo.save(iv2);
    }

    private PlacementDrive seedDrive(Long compId, String compName, String title, String role, String desc,
                                     double pkg, String loc, String type, LocalDate deadline, LocalDate driveDate,
                                     String status, double fee, int vacancies, String recruiterEmail) {
        PlacementDrive d = new PlacementDrive();
        d.setCompanyId(compId); d.setCompanyName(compName); d.setTitle(title); d.setJobRole(role);
        d.setJobDescription(desc); d.setPackageLpa(pkg); d.setLocation(loc); d.setEmploymentType(type);
        d.setApplicationDeadline(deadline); d.setDriveDate(driveDate); d.setStatus(status);
        d.setRegistrationFee(fee); d.setVacancies(vacancies); d.setRecruiterEmail(recruiterEmail);
        return driveRepo.save(d);
    }
}
