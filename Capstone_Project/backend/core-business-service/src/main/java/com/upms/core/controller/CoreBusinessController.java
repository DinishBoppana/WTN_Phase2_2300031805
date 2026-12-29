package com.upms.core.controller;

import com.upms.common.api.ApiResponse;
import com.upms.common.exception.BadRequestException;
import com.upms.common.filter.CorrelationIdFilter;
import com.upms.common.security.SecurityUtils;
import com.upms.common.security.UserPrincipal;
import com.upms.core.entity.WorkflowLog;
import com.upms.core.repository.WorkflowLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class CoreBusinessController {
    private static final Logger log = LoggerFactory.getLogger(CoreBusinessController.class);
    private final RestClient restClient;
    private final WorkflowLogRepository workflowRepo;

    private final String studentUrl;
    private final String companyUrl;
    private final String placementUrl;
    private final String eligibilityUrl;
    private final String applicationUrl;

    public CoreBusinessController(
            RestClient restClient,
            WorkflowLogRepository workflowRepo,
            @Value("${upms.services.student-url}") String studentUrl,
            @Value("${upms.services.company-url}") String companyUrl,
            @Value("${upms.services.placement-url}") String placementUrl,
            @Value("${upms.services.eligibility-url}") String eligibilityUrl,
            @Value("${upms.services.application-url}") String applicationUrl) {
        this.restClient = restClient;
        this.workflowRepo = workflowRepo;
        this.studentUrl = studentUrl;
        this.companyUrl = companyUrl;
        this.placementUrl = placementUrl;
        this.eligibilityUrl = eligibilityUrl;
        this.applicationUrl = applicationUrl;
    }

    @SuppressWarnings("unchecked")
    @GetMapping("/workflows/student/drives")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getStudentDrivesWithEligibility() {
        String token = SecurityUtils.getCurrentToken();
        Map<String, Object> student = getData(studentUrl + "/api/v1/students/me", token, new ParameterizedTypeReference<>() {});
        List<Map<String, Object>> drives = getData(placementUrl + "/api/v1/drives/published", token, new ParameterizedTypeReference<>() {});
        List<Map<String, Object>> myApps = getData(applicationUrl + "/api/v1/applications/mine", token, new ParameterizedTypeReference<>() {});

        Set<Long> appliedDriveIds = new HashSet<>();
        if (myApps != null) {
            for (Map<String, Object> a : myApps) {
                Object did = a.get("driveId");
                if (did instanceof Number n && !"WITHDRAWN".equals(a.get("status"))) {
                    appliedDriveIds.add(n.longValue());
                }
            }
        }

        Map<String, Object> snapshot = buildSnapshot(student);
        List<Map<String, Object>> enriched = new ArrayList<>();
        if (drives != null) {
            for (Map<String, Object> drive : drives) {
                Long driveId = ((Number) drive.get("id")).longValue();
                Map<String, Object> evaluation;
                try {
                    evaluation = postData(eligibilityUrl + "/api/v1/eligibility/evaluate/" + driveId, snapshot, token);
                } catch (Exception ex) {
                    log.warn("Eligibility evaluation fallback for drive {}: {}", driveId, ex.getMessage());
                    evaluation = Map.of("eligible", true, "reasons", List.of(), "passedChecks", List.of());
                }
                Map<String, Object> item = new LinkedHashMap<>(drive);
                item.put("eligibility", evaluation);
                item.put("alreadyApplied", appliedDriveIds.contains(driveId));
                enriched.add(item);
            }
        }
        return ResponseEntity.ok(ApiResponse.ok(enriched));
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/workflows/student/apply/{driveId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> applyWithEligibilityCheck(
            @PathVariable Long driveId,
            @RequestBody(required = false) Map<String, String> body) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        String token = SecurityUtils.getCurrentToken();

        Map<String, Object> student = getData(studentUrl + "/api/v1/students/me", token, new ParameterizedTypeReference<>() {});
        Map<String, Object> drive = getData(placementUrl + "/api/v1/drives/" + driveId, token, new ParameterizedTypeReference<>() {});
        Map<String, Object> evaluation = postData(eligibilityUrl + "/api/v1/eligibility/evaluate/" + driveId, buildSnapshot(student), token);

        boolean eligible = Boolean.TRUE.equals(evaluation.get("eligible"));
        if (!eligible) {
            List<String> reasons = (List<String>) evaluation.getOrDefault("reasons", List.of("Eligibility requirements not met"));
            workflowRepo.save(WorkflowLog.of("DRIVE_APPLICATION", current.getEmail(), "BLOCKED",
                    "Drive " + driveId + " rejected: " + String.join("; ", reasons)));
            throw new BadRequestException("Not eligible for this drive: " + String.join(" | ", reasons));
        }

        Map<String, Object> appReq = new HashMap<>();
        appReq.put("driveId", driveId);
        appReq.put("driveTitle", drive.get("title"));
        appReq.put("companyId", drive.get("companyId"));
        appReq.put("companyName", drive.get("companyName"));
        appReq.put("packageLpa", drive.get("packageLpa"));
        appReq.put("studentId", student.get("id"));
        appReq.put("studentEmail", student.get("email"));
        appReq.put("studentName", student.get("fullName"));
        appReq.put("department", student.get("department"));
        appReq.put("studentCgpa", student.get("cgpa"));
        appReq.put("resumeFileName", student.get("resumeFileName"));
        appReq.put("coverNote", body != null ? body.getOrDefault("coverNote", "") : "");

        Map<String, Object> created = postData(applicationUrl + "/api/v1/applications", appReq, token);
        workflowRepo.save(WorkflowLog.of("DRIVE_APPLICATION", current.getEmail(), "SUCCESS",
                "Applied to drive " + driveId + " (" + drive.get("companyName") + ")"));
        return ResponseEntity.ok(ApiResponse.ok("Eligibility verified and application submitted successfully", created));
    }

    @GetMapping("/analytics/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboardAnalytics() {
        String token = SecurityUtils.getCurrentToken();
        Map<String, Object> studentStats = safeStats(studentUrl + "/api/v1/students/stats", token);
        Map<String, Object> companyStats = safeStats(companyUrl + "/api/v1/companies/stats", token);
        Map<String, Object> driveStats = safeStats(placementUrl + "/api/v1/drives/stats", token);
        Map<String, Object> appStats = safeStats(applicationUrl + "/api/v1/applications/stats", token);

        Map<String, Object> aggregated = new LinkedHashMap<>();
        aggregated.put("students", studentStats);
        aggregated.put("companies", companyStats);
        aggregated.put("drives", driveStats);
        aggregated.put("applications", appStats);
        aggregated.put("recentWorkflows", workflowRepo.findTop50ByOrderByCreatedAtDesc());
        return ResponseEntity.ok(ApiResponse.ok(aggregated));
    }

    @GetMapping("/workflows/logs")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<List<WorkflowLog>>> workflowLogs() {
        return ResponseEntity.ok(ApiResponse.ok(workflowRepo.findTop50ByOrderByCreatedAtDesc()));
    }

    private Map<String, Object> buildSnapshot(Map<String, Object> s) {
        Map<String, Object> m = new HashMap<>();
        m.put("studentId", s.get("id"));
        m.put("email", s.get("email"));
        m.put("fullName", s.get("fullName"));
        m.put("department", s.get("department"));
        m.put("graduationYear", s.get("graduationYear"));
        m.put("cgpa", s.get("cgpa"));
        m.put("activeBacklogs", s.get("activeBacklogs"));
        m.put("tenthPercent", s.get("tenthPercent"));
        m.put("twelfthPercent", s.get("twelfthPercent"));
        m.put("skills", s.get("skills"));
        m.put("placementStatus", s.get("placementStatus"));
        return m;
    }

    private Map<String, Object> safeStats(String url, String token) {
        try {
            Map<String, Object> data = getData(url, token, new ParameterizedTypeReference<>() {});
            return data != null ? data : Map.of();
        } catch (Exception ex) {
            log.warn("Analytics sub-call failed for {}: {}", url, ex.getMessage());
            return Map.of();
        }
    }

    private <T> T getData(String url, String token, ParameterizedTypeReference<ApiResponse<T>> typeRef) {
        ApiResponse<T> resp = restClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(CorrelationIdFilter.CORRELATION_ID_HEADER, Objects.requireNonNullElse(MDC.get(CorrelationIdFilter.CORRELATION_ID_KEY), ""))
                .retrieve()
                .body(typeRef);
        return resp != null ? resp.getData() : null;
    }

    private Map<String, Object> postData(String url, Object body, String token) {
        ApiResponse<Map<String, Object>> resp = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(CorrelationIdFilter.CORRELATION_ID_HEADER, Objects.requireNonNullElse(MDC.get(CorrelationIdFilter.CORRELATION_ID_KEY), ""))
                .body(body)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return resp != null && resp.getData() != null ? resp.getData() : Map.of();
    }
}
