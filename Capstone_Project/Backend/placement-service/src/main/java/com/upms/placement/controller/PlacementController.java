package com.upms.placement.controller;

import com.upms.common.api.ApiResponse;
import com.upms.common.api.PageResponse;
import com.upms.common.enums.Role;
import com.upms.common.event.DomainEvent;
import com.upms.common.event.KafkaTopics;
import com.upms.common.exception.ResourceNotFoundException;
import com.upms.common.filter.CorrelationIdFilter;
import com.upms.common.security.SecurityUtils;
import com.upms.common.security.UserPrincipal;
import com.upms.placement.entity.InterviewSchedule;
import com.upms.placement.entity.PlacementDrive;
import com.upms.placement.entity.TestResult;
import com.upms.placement.repository.InterviewScheduleRepository;
import com.upms.placement.repository.PlacementDriveRepository;
import com.upms.placement.repository.TestResultRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class PlacementController {
    private static final Logger log = LoggerFactory.getLogger(PlacementController.class);
    private final PlacementDriveRepository driveRepo;
    private final TestResultRepository testRepo;
    private final InterviewScheduleRepository interviewRepo;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PlacementController(PlacementDriveRepository driveRepo, TestResultRepository testRepo,
                               InterviewScheduleRepository interviewRepo, KafkaTemplate<String, Object> kafkaTemplate) {
        this.driveRepo = driveRepo;
        this.testRepo = testRepo;
        this.interviewRepo = interviewRepo;
        this.kafkaTemplate = kafkaTemplate;
    }

    public record DriveRequest(
            @NotNull Long companyId, @NotBlank String companyName,
            @NotBlank String title, @NotBlank String jobRole, String jobDescription,
            @NotNull Double packageLpa, String location, String employmentType,
            LocalDate applicationDeadline, LocalDate driveDate, String recruitmentRounds,
            String status, Double registrationFee, Integer vacancies, String recruiterEmail
    ) {}

    public record TestResultRequest(
            @NotNull Long driveId, String driveTitle,
            @NotNull Long studentId, @NotBlank String studentEmail, @NotBlank String studentName,
            Long applicationId, @NotBlank String testType, @NotNull Double score, Double maxScore,
            @NotBlank String resultStatus, String remarks
    ) {}

    public record InterviewRequest(
            @NotNull Long driveId, String companyName, String driveTitle,
            @NotNull Long studentId, @NotBlank String studentEmail, @NotBlank String studentName,
            Long applicationId, @NotBlank String roundName, @NotNull LocalDateTime scheduledAt,
            String mode, String locationOrLink, String interviewerName
    ) {}

    public record InterviewOutcomeRequest(String status, String outcome, String feedback) {}

    // ---- Placement Drives ----
    @PostMapping("/drives")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<PlacementDrive>> createDrive(@Valid @RequestBody DriveRequest req) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        PlacementDrive d = new PlacementDrive();
        applyDrive(d, req, current);
        if (current.getRole() == Role.RECRUITER) {
            d.setStatus("DRAFT"); // Requires officer approval/publish
        } else if (req.status() != null && !req.status().isBlank()) {
            d.setStatus(req.status().toUpperCase());
        }
        d = driveRepo.save(d);
        if ("PUBLISHED".equals(d.getStatus())) publishDriveEvent(d);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Placement drive created", d));
    }

    @GetMapping("/drives")
    public ResponseEntity<ApiResponse<PageResponse<PlacementDrive>>> listDrives(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<PlacementDrive> res = driveRepo.search(search.trim(), status.trim(),
                PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                res.getContent(), res.getNumber(), res.getSize(),
                res.getTotalElements(), res.getTotalPages(), res.isLast())));
    }

    @GetMapping("/drives/all")
    public ResponseEntity<ApiResponse<List<PlacementDrive>>> allDrives() {
        return ResponseEntity.ok(ApiResponse.ok(driveRepo.findAll(Sort.by("createdAt").descending())));
    }

    @GetMapping("/drives/published")
    public ResponseEntity<ApiResponse<List<PlacementDrive>>> publishedDrives() {
        return ResponseEntity.ok(ApiResponse.ok(driveRepo.findByStatusIgnoreCase("PUBLISHED")));
    }

    @GetMapping("/drives/{id}")
    public ResponseEntity<ApiResponse<PlacementDrive>> getDrive(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(driveRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found: " + id))));
    }

    @PutMapping("/drives/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<PlacementDrive>> updateDrive(@PathVariable Long id,
                                                                   @Valid @RequestBody DriveRequest req) {
        PlacementDrive d = driveRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found: " + id));
        applyDrive(d, req, SecurityUtils.getCurrentUser());
        if (req.status() != null && !req.status().isBlank()) d.setStatus(req.status().toUpperCase());
        d = driveRepo.save(d);
        return ResponseEntity.ok(ApiResponse.ok("Placement drive updated", d));
    }

    @PatchMapping("/drives/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<PlacementDrive>> updateDriveStatus(@PathVariable Long id,
                                                                         @RequestBody Map<String, String> body) {
        PlacementDrive d = driveRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found: " + id));
        String status = body.getOrDefault("status", "PUBLISHED").toUpperCase();
        d.setStatus(status);
        d = driveRepo.save(d);
        if ("PUBLISHED".equals(status)) publishDriveEvent(d);
        return ResponseEntity.ok(ApiResponse.ok("Drive status updated to " + status, d));
    }

    @GetMapping("/drives/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> driveStats() {
        List<PlacementDrive> all = driveRepo.findAll();
        double avgPkg = all.isEmpty() ? 0.0 : all.stream().mapToDouble(PlacementDrive::getPackageLpa).average().orElse(0.0);
        double maxPkg = all.stream().mapToDouble(PlacementDrive::getPackageLpa).max().orElse(0.0);
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "totalDrives", all.size(),
                "publishedDrives", driveRepo.countByStatusIgnoreCase("PUBLISHED"),
                "completedDrives", driveRepo.countByStatusIgnoreCase("COMPLETED"),
                "draftDrives", driveRepo.countByStatusIgnoreCase("DRAFT"),
                "averageOfferedPackageLpa", Math.round(avgPkg * 100.0) / 100.0,
                "highestOfferedPackageLpa", maxPkg
        )));
    }

    // ---- Test Results (Aptitude & Technical) ----
    @PostMapping("/test-results")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<TestResult>> recordTestResult(@Valid @RequestBody TestResultRequest req) {
        PlacementDrive drive = driveRepo.findById(req.driveId())
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found: " + req.driveId()));
        TestResult tr = new TestResult();
        tr.setDriveId(drive.getId());
        tr.setDriveTitle(req.driveTitle() != null ? req.driveTitle() : drive.getTitle());
        tr.setStudentId(req.studentId());
        tr.setStudentEmail(req.studentEmail().toLowerCase());
        tr.setStudentName(req.studentName());
        tr.setApplicationId(req.applicationId());
        tr.setTestType(req.testType().toUpperCase());
        tr.setScore(req.score());
        tr.setMaxScore(req.maxScore() != null ? req.maxScore() : 100.0);
        tr.setResultStatus(req.resultStatus().toUpperCase());
        tr.setRemarks(req.remarks());
        tr.setEvaluatedBy(SecurityUtils.getCurrentUser().getEmail());
        tr = testRepo.save(tr);

        publishNotification(tr.getStudentEmail(), "Test Result Published: " + tr.getTestType(),
                "Your " + tr.getTestType() + " result for " + drive.getTitle() + ": " +
                        tr.getScore() + "/" + tr.getMaxScore() + " (" + tr.getResultStatus() + ").",
                "TEST_RESULT");
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Test result recorded", tr));
    }

    @GetMapping("/test-results")
    public ResponseEntity<ApiResponse<List<TestResult>>> listTestResults(@RequestParam(required = false) Long driveId) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current.getRole() == Role.STUDENT) {
            return ResponseEntity.ok(ApiResponse.ok(testRepo.findByStudentEmailIgnoreCaseOrderByEvaluatedAtDesc(current.getEmail())));
        }
        if (driveId != null) {
            return ResponseEntity.ok(ApiResponse.ok(testRepo.findByDriveIdOrderByEvaluatedAtDesc(driveId)));
        }
        return ResponseEntity.ok(ApiResponse.ok(testRepo.findAllByOrderByEvaluatedAtDesc()));
    }

    @GetMapping("/test-results/mine")
    public ResponseEntity<ApiResponse<List<TestResult>>> myTestResults() {
        return ResponseEntity.ok(ApiResponse.ok(
                testRepo.findByStudentEmailIgnoreCaseOrderByEvaluatedAtDesc(SecurityUtils.getCurrentUser().getEmail())));
    }

    // ---- Interviews ----
    @PostMapping("/interviews")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<InterviewSchedule>> scheduleInterview(@Valid @RequestBody InterviewRequest req) {
        PlacementDrive drive = driveRepo.findById(req.driveId())
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found: " + req.driveId()));
        InterviewSchedule iv = new InterviewSchedule();
        iv.setDriveId(drive.getId());
        iv.setCompanyName(req.companyName() != null ? req.companyName() : drive.getCompanyName());
        iv.setDriveTitle(req.driveTitle() != null ? req.driveTitle() : drive.getTitle());
        iv.setStudentId(req.studentId());
        iv.setStudentEmail(req.studentEmail().toLowerCase());
        iv.setStudentName(req.studentName());
        iv.setApplicationId(req.applicationId());
        iv.setRoundName(req.roundName());
        iv.setScheduledAt(req.scheduledAt());
        iv.setMode(req.mode() != null ? req.mode().toUpperCase() : "ONLINE");
        iv.setLocationOrLink(req.locationOrLink());
        iv.setInterviewerName(req.interviewerName());
        iv = interviewRepo.save(iv);

        sendEvent(KafkaTopics.INTERVIEW_SCHEDULED, String.valueOf(iv.getId()), "INTERVIEW_SCHEDULED", Map.of(
                "interviewId", iv.getId(),
                "driveId", iv.getDriveId(),
                "companyName", iv.getCompanyName(),
                "driveTitle", iv.getDriveTitle(),
                "studentEmail", iv.getStudentEmail(),
                "studentName", iv.getStudentName(),
                "roundName", iv.getRoundName(),
                "scheduledAt", iv.getScheduledAt().toString(),
                "mode", iv.getMode(),
                "locationOrLink", iv.getLocationOrLink() != null ? iv.getLocationOrLink() : ""
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Interview scheduled", iv));
    }

    @GetMapping("/interviews")
    public ResponseEntity<ApiResponse<List<InterviewSchedule>>> listInterviews(@RequestParam(required = false) Long driveId) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current.getRole() == Role.STUDENT) {
            return ResponseEntity.ok(ApiResponse.ok(interviewRepo.findByStudentEmailIgnoreCaseOrderByScheduledAtAsc(current.getEmail())));
        }
        if (driveId != null) {
            return ResponseEntity.ok(ApiResponse.ok(interviewRepo.findByDriveIdOrderByScheduledAtAsc(driveId)));
        }
        return ResponseEntity.ok(ApiResponse.ok(interviewRepo.findAllByOrderByScheduledAtAsc()));
    }

    @GetMapping("/interviews/mine")
    public ResponseEntity<ApiResponse<List<InterviewSchedule>>> myInterviews() {
        return ResponseEntity.ok(ApiResponse.ok(
                interviewRepo.findByStudentEmailIgnoreCaseOrderByScheduledAtAsc(SecurityUtils.getCurrentUser().getEmail())));
    }

    @PatchMapping("/interviews/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<InterviewSchedule>> updateInterviewOutcome(@PathVariable Long id,
                                                                                 @RequestBody InterviewOutcomeRequest req) {
        InterviewSchedule iv = interviewRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found: " + id));
        if (req.status() != null) iv.setStatus(req.status().toUpperCase());
        if (req.outcome() != null) iv.setOutcome(req.outcome().toUpperCase());
        if (req.feedback() != null) iv.setFeedback(req.feedback());
        iv = interviewRepo.save(iv);

        if ("SELECTED".equals(iv.getOutcome())) {
            PlacementDrive drive = driveRepo.findById(iv.getDriveId()).orElse(null);
            sendEvent(KafkaTopics.STUDENT_SELECTED, iv.getStudentEmail(), "STUDENT_SELECTED", Map.of(
                    "studentEmail", iv.getStudentEmail(),
                    "studentName", iv.getStudentName(),
                    "companyName", iv.getCompanyName(),
                    "driveTitle", iv.getDriveTitle(),
                    "packageLpa", drive != null ? drive.getPackageLpa() : 0.0
            ));
        } else if ("REJECTED".equals(iv.getOutcome())) {
            sendEvent(KafkaTopics.STUDENT_REJECTED, iv.getStudentEmail(), "STUDENT_REJECTED", Map.of(
                    "studentEmail", iv.getStudentEmail(),
                    "studentName", iv.getStudentName(),
                    "companyName", iv.getCompanyName(),
                    "driveTitle", iv.getDriveTitle()
            ));
        }
        return ResponseEntity.ok(ApiResponse.ok("Interview updated", iv));
    }

    private void applyDrive(PlacementDrive d, DriveRequest req, UserPrincipal current) {
        d.setCompanyId(req.companyId());
        d.setCompanyName(req.companyName().trim());
        d.setTitle(req.title().trim());
        d.setJobRole(req.jobRole().trim());
        d.setJobDescription(req.jobDescription());
        d.setPackageLpa(req.packageLpa());
        d.setLocation(req.location());
        if (req.employmentType() != null) d.setEmploymentType(req.employmentType().toUpperCase());
        d.setApplicationDeadline(req.applicationDeadline());
        d.setDriveDate(req.driveDate());
        if (req.recruitmentRounds() != null) d.setRecruitmentRounds(req.recruitmentRounds());
        d.setRegistrationFee(req.registrationFee() != null ? req.registrationFee() : 0.0);
        if (req.vacancies() != null) d.setVacancies(req.vacancies());
        d.setRecruiterEmail(req.recruiterEmail() != null ? req.recruiterEmail() : current.getEmail());
    }

    private void publishDriveEvent(PlacementDrive d) {
        sendEvent(KafkaTopics.PLACEMENT_DRIVE_PUBLISHED, String.valueOf(d.getId()), "PLACEMENT_DRIVE_PUBLISHED", Map.of(
                "driveId", d.getId(),
                "companyName", d.getCompanyName(),
                "title", d.getTitle(),
                "jobRole", d.getJobRole(),
                "packageLpa", d.getPackageLpa(),
                "deadline", d.getApplicationDeadline() != null ? d.getApplicationDeadline().toString() : ""
        ));
    }

    private void publishNotification(String recipient, String title, String message, String category) {
        sendEvent(KafkaTopics.NOTIFICATION_REQUESTED, recipient, "NOTIFICATION_REQUESTED", Map.of(
                "recipientEmail", recipient, "title", title, "message", message, "category", category
        ));
    }

    private void sendEvent(String topic, String key, String type, Map<String, Object> payload) {
        DomainEvent ev = DomainEvent.of(type, "placement-service", MDC.get(CorrelationIdFilter.CORRELATION_ID_KEY), payload);
        try {
            kafkaTemplate.send(topic, key, ev);
        } catch (Exception ex) {
            log.warn("Kafka unavailable for topic={}: {}", topic, ex.getMessage());
        }
    }
}
