package com.upms.company.controller;

import com.upms.common.api.ApiResponse;
import com.upms.common.api.PageResponse;
import com.upms.common.enums.Role;
import com.upms.common.event.DomainEvent;
import com.upms.common.event.KafkaTopics;
import com.upms.common.exception.ConflictException;
import com.upms.common.exception.ForbiddenException;
import com.upms.common.exception.ResourceNotFoundException;
import com.upms.common.filter.CorrelationIdFilter;
import com.upms.common.security.SecurityUtils;
import com.upms.common.security.UserPrincipal;
import com.upms.company.entity.Company;
import com.upms.company.repository.CompanyRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/companies")
public class CompanyController {
    private static final Logger log = LoggerFactory.getLogger(CompanyController.class);
    private final CompanyRepository repo;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CompanyController(CompanyRepository repo, KafkaTemplate<String, Object> kafkaTemplate) {
        this.repo = repo;
        this.kafkaTemplate = kafkaTemplate;
    }

    public record CompanyRequest(
            @NotBlank String name,
            @NotBlank String industry,
            @NotBlank String location,
            String website, String description,
            String recruiterName, String recruiterEmail, String recruiterPhone, String companySize
    ) {}

    public record ApprovalRequest(String status, String remarks) {}

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<Company>> createCompany(@Valid @RequestBody CompanyRequest req) {
        if (repo.existsByNameIgnoreCase(req.name().trim())) {
            throw new ConflictException("Company already registered: " + req.name());
        }
        UserPrincipal current = SecurityUtils.getCurrentUser();
        Company c = new Company();
        c.setName(req.name().trim());
        c.setIndustry(req.industry().trim());
        c.setLocation(req.location().trim());
        c.setWebsite(req.website());
        c.setDescription(req.description());
        c.setRecruiterName(req.recruiterName() != null ? req.recruiterName() : current.getFullName());
        c.setRecruiterEmail(req.recruiterEmail() != null && !req.recruiterEmail().isBlank()
                ? req.recruiterEmail().trim().toLowerCase() : current.getEmail().toLowerCase());
        c.setRecruiterPhone(req.recruiterPhone());
        c.setCompanySize(req.companySize());
        if (current.getRole() == Role.ADMIN || current.getRole() == Role.PLACEMENT_OFFICER) {
            c.setApprovalStatus("APPROVED");
            c.setApprovedBy(current.getEmail());
            c.setApprovedAt(Instant.now());
        } else {
            c.setApprovalStatus("PENDING");
        }
        c = repo.save(c);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Company registered successfully", c));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Company>>> listCompanies(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Company> res = repo.search(search.trim(), status.trim(),
                PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                res.getContent(), res.getNumber(), res.getSize(),
                res.getTotalElements(), res.getTotalPages(), res.isLast())));
    }

    @GetMapping("/approved")
    public ResponseEntity<ApiResponse<List<Company>>> approvedCompanies() {
        return ResponseEntity.ok(ApiResponse.ok(repo.findByApprovalStatusIgnoreCase("APPROVED")));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN','PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<List<Company>>> myCompanies() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current.getRole() == Role.ADMIN || current.getRole() == Role.PLACEMENT_OFFICER) {
            return ResponseEntity.ok(ApiResponse.ok(repo.findAll()));
        }
        return ResponseEntity.ok(ApiResponse.ok(repo.findByRecruiterEmailIgnoreCase(current.getEmail())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Company>> getCompany(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id))));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<Company>> updateCompany(@PathVariable Long id,
                                                              @Valid @RequestBody CompanyRequest req) {
        Company c = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current.getRole() == Role.RECRUITER && !c.getRecruiterEmail().equalsIgnoreCase(current.getEmail())) {
            throw new ForbiddenException("Cannot edit another company's profile");
        }
        c.setName(req.name().trim());
        c.setIndustry(req.industry().trim());
        c.setLocation(req.location().trim());
        c.setWebsite(req.website());
        c.setDescription(req.description());
        if (req.recruiterName() != null) c.setRecruiterName(req.recruiterName());
        if (req.recruiterPhone() != null) c.setRecruiterPhone(req.recruiterPhone());
        if (req.companySize() != null) c.setCompanySize(req.companySize());
        return ResponseEntity.ok(ApiResponse.ok("Company updated", repo.save(c)));
    }

    @PatchMapping("/{id}/approval")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<Company>> approveOrReject(@PathVariable Long id,
                                                                @RequestBody ApprovalRequest req) {
        Company c = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));
        UserPrincipal current = SecurityUtils.getCurrentUser();
        String status = req.status() != null ? req.status().toUpperCase() : "APPROVED";
        c.setApprovalStatus(status);
        c.setApprovalRemarks(req.remarks());
        c.setApprovedBy(current.getEmail());
        c.setApprovedAt(Instant.now());
        c = repo.save(c);

        if ("APPROVED".equals(status)) {
            DomainEvent ev = DomainEvent.of("COMPANY_APPROVED", "company-service",
                    MDC.get(CorrelationIdFilter.CORRELATION_ID_KEY),
                    Map.of("companyId", c.getId(), "companyName", c.getName(),
                            "recruiterEmail", c.getRecruiterEmail(), "approvedBy", current.getEmail()));
            try {
                kafkaTemplate.send(KafkaTopics.COMPANY_APPROVED, String.valueOf(c.getId()), ev);
            } catch (Exception ex) {
                log.warn("Kafka unavailable for company-approved: {}", ex.getMessage());
            }
        }
        return ResponseEntity.ok(ApiResponse.ok("Company status updated to " + status, c));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> stats() {
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "totalCompanies", repo.count(),
                "approvedCompanies", repo.countByApprovalStatusIgnoreCase("APPROVED"),
                "pendingCompanies", repo.countByApprovalStatusIgnoreCase("PENDING"),
                "rejectedCompanies", repo.countByApprovalStatusIgnoreCase("REJECTED")
        )));
    }
}
