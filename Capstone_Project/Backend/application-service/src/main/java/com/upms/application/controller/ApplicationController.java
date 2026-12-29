package com.upms.application.controller;

import com.upms.application.entity.PlacementApplication;
import com.upms.application.repository.ApplicationRepository;
import com.upms.common.api.ApiResponse;
import com.upms.common.api.PageResponse;
import com.upms.common.enums.ApplicationStatus;
import com.upms.common.enums.Role;
import com.upms.common.event.DomainEvent;
import com.upms.common.event.KafkaTopics;
import com.upms.common.exception.BadRequestException;
import com.upms.common.exception.ConflictException;
import com.upms.common.exception.ForbiddenException;
import com.upms.common.exception.ResourceNotFoundException;
import com.upms.common.filter.CorrelationIdFilter;
import com.upms.common.security.SecurityUtils;
import com.upms.common.security.UserPrincipal;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {
    private static final Logger log = LoggerFactory.getLogger(ApplicationController.class);
    private final ApplicationRepository repo;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ApplicationController(ApplicationRepository repo, KafkaTemplate<String, Object> kafkaTemplate) {
        this.repo = repo;
        this.kafkaTemplate = kafkaTemplate;
    }

    public record SubmitApplicationRequest(
            @NotNull Long driveId, @NotBlank String driveTitle,
            @NotNull Long companyId, @NotBlank String companyName, Double packageLpa,
            Long studentId, String studentEmail, String studentName,
            String department, Double studentCgpa, String resumeFileName, String coverNote
    ) {}

    public record UpdateStatusRequest(@NotNull ApplicationStatus status, String remarks) {}

    @PostMapping
    @Transactional
    public ResponseEntity<ApiResponse<PlacementApplication>> submit(@Valid @RequestBody SubmitApplicationRequest req) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        String email = (current.getRole() == Role.STUDENT || req.studentEmail() == null)
                ? current.getEmail().toLowerCase() : req.studentEmail().toLowerCase();

        if (repo.existsByDriveIdAndStudentEmailIgnoreCase(req.driveId(), email)) {
            throw new ConflictException("You have already applied to this placement drive");
        }

        PlacementApplication app = new PlacementApplication();
        app.setDriveId(req.driveId());
        app.setDriveTitle(req.driveTitle());
        app.setCompanyId(req.companyId());
        app.setCompanyName(req.companyName());
        app.setPackageLpa(req.packageLpa());
        app.setStudentId(req.studentId() != null ? req.studentId() : current.getUserId());
        app.setStudentEmail(email);
        app.setStudentName(req.studentName() != null ? req.studentName() : current.getFullName());
        app.setDepartment(req.department());
        app.setStudentCgpa(req.studentCgpa());
        app.setResumeFileName(req.resumeFileName());
        app.setCoverNote(req.coverNote());
        app.setStatus(ApplicationStatus.APPLIED);
        app.addHistory(null, ApplicationStatus.APPLIED, current.getEmail(), "Application submitted");
        app = repo.save(app);

        publish(KafkaTopics.APPLICATION_SUBMITTED, String.valueOf(app.getId()), "APPLICATION_SUBMITTED", Map.of(
                "applicationId", app.getId(),
                "driveId", app.getDriveId(),
                "driveTitle", app.getDriveTitle(),
                "companyName", app.getCompanyName(),
                "studentEmail", app.getStudentEmail(),
                "studentName", app.getStudentName()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Application submitted successfully", app));
    }

    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<List<PlacementApplication>>> myApplications() {
        return ResponseEntity.ok(ApiResponse.ok(
                repo.findByStudentEmailIgnoreCaseOrderByAppliedAtDesc(SecurityUtils.getCurrentUser().getEmail())));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<PageResponse<PlacementApplication>>> listApplications(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) Long driveId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<PlacementApplication> res = repo.search(search.trim(), status, driveId,
                PageRequest.of(page, size, Sort.by("appliedAt").descending()));
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                res.getContent(), res.getNumber(), res.getSize(),
                res.getTotalElements(), res.getTotalPages(), res.isLast())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlacementApplication>> getById(@PathVariable Long id) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        PlacementApplication app = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
        if (current.getRole() == Role.STUDENT && !app.getStudentEmail().equalsIgnoreCase(current.getEmail())) {
            throw new ForbiddenException("Access denied");
        }
        return ResponseEntity.ok(ApiResponse.ok(app));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    @Transactional
    public ResponseEntity<ApiResponse<PlacementApplication>> updateStatus(@PathVariable Long id,
                                                                          @Valid @RequestBody UpdateStatusRequest req) {
        PlacementApplication app = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
        ApplicationStatus oldStatus = app.getStatus();
        UserPrincipal actor = SecurityUtils.getCurrentUser();
        app.setStatus(req.status());
        app.setRemarks(req.remarks());
        app.addHistory(oldStatus, req.status(), actor.getEmail(), req.remarks());
        app = repo.save(app);

        Map<String, Object> payload = new HashMap<>();
        payload.put("applicationId", app.getId());
        payload.put("driveId", app.getDriveId());
        payload.put("driveTitle", app.getDriveTitle());
        payload.put("companyName", app.getCompanyName());
        payload.put("studentEmail", app.getStudentEmail());
        payload.put("studentName", app.getStudentName());
        payload.put("oldStatus", oldStatus.name());
        payload.put("newStatus", req.status().name());
        payload.put("packageLpa", app.getPackageLpa() != null ? app.getPackageLpa() : 0.0);

        publish(KafkaTopics.APPLICATION_STATUS_UPDATED, String.valueOf(app.getId()), "APPLICATION_STATUS_UPDATED", payload);
        if (req.status() == ApplicationStatus.SELECTED) {
            publish(KafkaTopics.STUDENT_SELECTED, app.getStudentEmail(), "STUDENT_SELECTED", payload);
        } else if (req.status() == ApplicationStatus.REJECTED) {
            publish(KafkaTopics.STUDENT_REJECTED, app.getStudentEmail(), "STUDENT_REJECTED", payload);
        }
        return ResponseEntity.ok(ApiResponse.ok("Application status updated to " + req.status(), app));
    }

    @PostMapping("/{id}/withdraw")
    @Transactional
    public ResponseEntity<ApiResponse<PlacementApplication>> withdraw(@PathVariable Long id) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        PlacementApplication app = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
        if (!app.getStudentEmail().equalsIgnoreCase(current.getEmail()) && current.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Cannot withdraw another student's application");
        }
        if (app.getStatus() == ApplicationStatus.SELECTED || app.getStatus() == ApplicationStatus.REJECTED
                || app.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new BadRequestException("Application cannot be withdrawn in status " + app.getStatus());
        }
        ApplicationStatus oldStatus = app.getStatus();
        app.setStatus(ApplicationStatus.WITHDRAWN);
        app.addHistory(oldStatus, ApplicationStatus.WITHDRAWN, current.getEmail(), "Withdrawn by student");
        return ResponseEntity.ok(ApiResponse.ok("Application withdrawn", repo.save(app)));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> stats() {
        List<PlacementApplication> all = repo.findAll();
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            byStatus.put(s.name(), 0L);
        }
        Map<String, Long> byCompany = new LinkedHashMap<>();
        Map<String, Long> selectedByCompany = new LinkedHashMap<>();
        for (PlacementApplication a : all) {
            byStatus.put(a.getStatus().name(), byStatus.getOrDefault(a.getStatus().name(), 0L) + 1);
            byCompany.put(a.getCompanyName(), byCompany.getOrDefault(a.getCompanyName(), 0L) + 1);
            if (a.getStatus() == ApplicationStatus.SELECTED) {
                selectedByCompany.put(a.getCompanyName(), selectedByCompany.getOrDefault(a.getCompanyName(), 0L) + 1);
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalApplications", all.size());
        result.put("selectedCount", byStatus.getOrDefault("SELECTED", 0L));
        result.put("statusDistribution", byStatus);
        result.put("applicationsByCompany", byCompany);
        result.put("selectionsByCompany", selectedByCompany);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    private void publish(String topic, String key, String type, Map<String, Object> payload) {
        DomainEvent ev = DomainEvent.of(type, "application-service", MDC.get(CorrelationIdFilter.CORRELATION_ID_KEY), payload);
        try {
            kafkaTemplate.send(topic, key, ev);
        } catch (Exception ex) {
            log.warn("Kafka unavailable for topic={}: {}", topic, ex.getMessage());
        }
    }
}
