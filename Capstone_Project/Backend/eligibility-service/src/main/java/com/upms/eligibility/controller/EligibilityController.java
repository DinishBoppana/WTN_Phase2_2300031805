package com.upms.eligibility.controller;

import com.upms.common.api.ApiResponse;
import com.upms.common.event.DomainEvent;
import com.upms.common.event.KafkaTopics;
import com.upms.common.exception.ResourceNotFoundException;
import com.upms.common.filter.CorrelationIdFilter;
import com.upms.eligibility.entity.EligibilityCriteria;
import com.upms.eligibility.repository.EligibilityCriteriaRepository;
import com.upms.eligibility.service.EligibilityEvaluator;
import com.upms.eligibility.service.EligibilityEvaluator.EvaluationResult;
import com.upms.eligibility.service.EligibilityEvaluator.StudentSnapshot;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/eligibility")
public class EligibilityController {
    private static final Logger log = LoggerFactory.getLogger(EligibilityController.class);
    private final EligibilityCriteriaRepository repo;
    private final EligibilityEvaluator evaluator;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public EligibilityController(EligibilityCriteriaRepository repo, EligibilityEvaluator evaluator,
                                 KafkaTemplate<String, Object> kafkaTemplate) {
        this.repo = repo;
        this.evaluator = evaluator;
        this.kafkaTemplate = kafkaTemplate;
    }

    public record CriteriaRequest(
            @NotNull Long driveId, String driveTitle,
            @NotNull @DecimalMin("0.0") @DecimalMax("10.0") Double minCgpa,
            String allowedDepartments, Integer graduationYear,
            @Min(0) Integer maxBacklogs,
            @DecimalMin("0.0") @DecimalMax("100.0") Double minTenthPercent,
            @DecimalMin("0.0") @DecimalMax("100.0") Double minTwelfthPercent,
            String requiredSkills, String additionalNotes, Boolean allowAlreadyPlaced
    ) {}

    public record BatchEvaluateRequest(Long driveId, List<StudentSnapshot> students) {}

    @PostMapping("/criteria")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<EligibilityCriteria>> saveCriteria(@Valid @RequestBody CriteriaRequest req) {
        EligibilityCriteria c = repo.findByDriveId(req.driveId()).orElseGet(EligibilityCriteria::new);
        c.setDriveId(req.driveId());
        if (req.driveTitle() != null) c.setDriveTitle(req.driveTitle());
        c.setMinCgpa(req.minCgpa());
        c.setAllowedDepartments(req.allowedDepartments() != null ? req.allowedDepartments().toUpperCase() : "ALL");
        c.setGraduationYear(req.graduationYear());
        c.setMaxBacklogs(req.maxBacklogs() != null ? req.maxBacklogs() : 0);
        c.setMinTenthPercent(req.minTenthPercent() != null ? req.minTenthPercent() : 0.0);
        c.setMinTwelfthPercent(req.minTwelfthPercent() != null ? req.minTwelfthPercent() : 0.0);
        c.setRequiredSkills(req.requiredSkills());
        c.setAdditionalNotes(req.additionalNotes());
        c.setAllowAlreadyPlaced(Boolean.TRUE.equals(req.allowAlreadyPlaced()));
        return ResponseEntity.ok(ApiResponse.ok("Eligibility criteria saved", repo.save(c)));
    }

    @GetMapping("/criteria")
    public ResponseEntity<ApiResponse<List<EligibilityCriteria>>> listAll() {
        return ResponseEntity.ok(ApiResponse.ok(repo.findAll()));
    }

    @GetMapping("/criteria/{driveId}")
    public ResponseEntity<ApiResponse<EligibilityCriteria>> getByDrive(@PathVariable Long driveId) {
        return ResponseEntity.ok(ApiResponse.ok(repo.findByDriveId(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("No eligibility criteria configured for drive " + driveId))));
    }

    @PostMapping("/evaluate/{driveId}")
    public ResponseEntity<ApiResponse<EvaluationResult>> evaluate(@PathVariable Long driveId,
                                                                  @RequestBody StudentSnapshot student) {
        EligibilityCriteria criteria = repo.findByDriveId(driveId).orElseGet(() -> defaultCriteria(driveId));
        EvaluationResult result = evaluator.evaluate(criteria, student);
        publishEvaluated(result);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping("/evaluate-batch")
    public ResponseEntity<ApiResponse<List<EvaluationResult>>> evaluateBatch(@RequestBody BatchEvaluateRequest req) {
        EligibilityCriteria criteria = repo.findByDriveId(req.driveId())
                .orElseGet(() -> defaultCriteria(req.driveId()));
        List<EvaluationResult> results = req.students().stream()
                .map(s -> evaluator.evaluate(criteria, s)).toList();
        return ResponseEntity.ok(ApiResponse.ok(results));
    }

    @PostMapping("/evaluate-all-drives")
    public ResponseEntity<ApiResponse<List<EvaluationResult>>> evaluateAllDrives(@RequestBody StudentSnapshot student) {
        List<EvaluationResult> results = repo.findAll().stream()
                .map(c -> evaluator.evaluate(c, student)).toList();
        return ResponseEntity.ok(ApiResponse.ok(results));
    }

    private EligibilityCriteria defaultCriteria(Long driveId) {
        EligibilityCriteria c = new EligibilityCriteria();
        c.setDriveId(driveId);
        c.setMinCgpa(6.0);
        c.setAllowedDepartments("ALL");
        c.setMaxBacklogs(0);
        c.setMinTenthPercent(0.0);
        c.setMinTwelfthPercent(0.0);
        c.setGraduationYear(null);
        c.setAllowAlreadyPlaced(false);
        return c;
    }

    private void publishEvaluated(EvaluationResult result) {
        DomainEvent ev = DomainEvent.of("ELIGIBILITY_EVALUATED", "eligibility-service",
                MDC.get(CorrelationIdFilter.CORRELATION_ID_KEY),
                Map.of("driveId", result.driveId(), "studentEmail", result.studentEmail(),
                        "eligible", result.eligible(), "reasons", result.reasons()));
        try {
            kafkaTemplate.send(KafkaTopics.ELIGIBILITY_EVALUATED, result.driveId() + ":" + result.studentEmail(), ev);
        } catch (Exception ex) {
            log.warn("Kafka unavailable for eligibility-evaluated: {}", ex.getMessage());
        }
    }
}
