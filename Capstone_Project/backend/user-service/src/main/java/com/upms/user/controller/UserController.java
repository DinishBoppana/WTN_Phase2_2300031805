package com.upms.user.controller;

import com.upms.common.api.ApiResponse;
import com.upms.common.api.PageResponse;
import com.upms.common.enums.Role;
import com.upms.common.exception.ConflictException;
import com.upms.common.exception.ForbiddenException;
import com.upms.common.exception.ResourceNotFoundException;
import com.upms.common.security.SecurityUtils;
import com.upms.common.security.UserPrincipal;
import com.upms.user.entity.AcademicConfig;
import com.upms.user.entity.AuditLog;
import com.upms.user.entity.Department;
import com.upms.user.entity.UserRecord;
import com.upms.user.repository.AcademicConfigRepository;
import com.upms.user.repository.AuditLogRepository;
import com.upms.user.repository.DepartmentRepository;
import com.upms.user.repository.UserRecordRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class UserController {
    private final UserRecordRepository userRepo;
    private final DepartmentRepository deptRepo;
    private final AcademicConfigRepository configRepo;
    private final AuditLogRepository auditRepo;

    public UserController(UserRecordRepository userRepo, DepartmentRepository deptRepo,
                          AcademicConfigRepository configRepo, AuditLogRepository auditRepo) {
        this.userRepo = userRepo;
        this.deptRepo = deptRepo;
        this.configRepo = configRepo;
        this.auditRepo = auditRepo;
    }

    public record UpdateUserRequest(String fullName, String department, String phone, String designation) {}
    public record CreateDepartmentRequest(@NotBlank String code, @NotBlank String name, String headOfDepartment) {}
    public record AuditLogRequest(String action, String description, String serviceName) {}

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<PageResponse<UserRecord>>> listUsers(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pr = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<UserRecord> result;
        if (!search.isBlank()) {
            result = userRepo.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(search, search, pr);
        } else if (role != null) {
            result = userRepo.findByRole(role, pr);
        } else {
            result = userRepo.findAll(pr);
        }
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.isLast())));
    }

    @GetMapping("/users/me")
    public ResponseEntity<ApiResponse<UserRecord>> myProfile() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        UserRecord record = userRepo.findByEmailIgnoreCase(current.getEmail())
                .orElseGet(() -> {
                    UserRecord u = new UserRecord();
                    u.setAuthUserId(current.getUserId());
                    u.setEmail(current.getEmail());
                    u.setFullName(current.getFullName());
                    u.setRole(current.getRole());
                    return userRepo.save(u);
                });
        return ResponseEntity.ok(ApiResponse.ok(record));
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<UserRecord>> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id))));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserRecord>> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest req) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        UserRecord user = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        if (current.getRole() != Role.ADMIN && !user.getEmail().equalsIgnoreCase(current.getEmail())) {
            throw new ForbiddenException("Cannot edit another user's profile");
        }
        if (req.fullName() != null && !req.fullName().isBlank()) user.setFullName(req.fullName().trim());
        if (req.department() != null) user.setDepartment(req.department().trim());
        if (req.phone() != null) user.setPhone(req.phone().trim());
        if (req.designation() != null) user.setDesignation(req.designation().trim());
        user = userRepo.save(user);
        auditRepo.save(AuditLog.of(current.getEmail(), current.getRole().name(), "user-service",
                "USER_UPDATED", "Updated user profile: " + user.getEmail()));
        return ResponseEntity.ok(ApiResponse.ok("User updated", user));
    }

    @PatchMapping("/users/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserRecord>> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        UserRecord user = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        boolean active = Boolean.TRUE.equals(body.get("active"));
        user.setActive(active);
        user = userRepo.save(user);
        UserPrincipal current = SecurityUtils.getCurrentUser();
        auditRepo.save(AuditLog.of(current.getEmail(), current.getRole().name(), "user-service",
                active ? "USER_ACTIVATED" : "USER_DEACTIVATED", "User: " + user.getEmail()));
        return ResponseEntity.ok(ApiResponse.ok("User status updated", user));
    }

    @PatchMapping("/users/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserRecord>> changeRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        UserRecord user = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        Role newRole = Role.valueOf(body.get("role"));
        user.setRole(newRole);
        user = userRepo.save(user);
        UserPrincipal current = SecurityUtils.getCurrentUser();
        auditRepo.save(AuditLog.of(current.getEmail(), current.getRole().name(), "user-service",
                "ROLE_CHANGED", "Changed " + user.getEmail() + " role to " + newRole));
        return ResponseEntity.ok(ApiResponse.ok("Role updated", user));
    }

    @GetMapping("/users/summary")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<Map<String, Long>>> userSummary() {
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "total", userRepo.count(),
                "students", userRepo.countByRole(Role.STUDENT),
                "recruiters", userRepo.countByRole(Role.RECRUITER),
                "officers", userRepo.countByRole(Role.PLACEMENT_OFFICER),
                "admins", userRepo.countByRole(Role.ADMIN)
        )));
    }

    // ---- Departments ----
    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<List<Department>>> listDepartments() {
        return ResponseEntity.ok(ApiResponse.ok(deptRepo.findByActiveTrueOrderByNameAsc()));
    }

    @PostMapping("/departments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Department>> createDepartment(@Valid @RequestBody CreateDepartmentRequest req) {
        if (deptRepo.existsByCodeIgnoreCase(req.code().trim())) {
            throw new ConflictException("Department code already exists: " + req.code());
        }
        Department d = new Department();
        d.setCode(req.code().trim().toUpperCase());
        d.setName(req.name().trim());
        d.setHeadOfDepartment(req.headOfDepartment());
        d.setActive(true);
        d = deptRepo.save(d);
        UserPrincipal current = SecurityUtils.getCurrentUser();
        auditRepo.save(AuditLog.of(current.getEmail(), current.getRole().name(), "user-service",
                "DEPARTMENT_CREATED", "Created department " + d.getCode() + " - " + d.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Department created", d));
    }

    @DeleteMapping("/departments/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable Long id) {
        Department d = deptRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        d.setActive(false);
        deptRepo.save(d);
        return ResponseEntity.ok(ApiResponse.ok("Department deactivated", null));
    }

    // ---- Academic Configuration ----
    @GetMapping("/academic-config")
    public ResponseEntity<ApiResponse<List<AcademicConfig>>> listAcademicConfigs() {
        return ResponseEntity.ok(ApiResponse.ok(configRepo.findAll()));
    }

    @PostMapping("/academic-config")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<AcademicConfig>> saveAcademicConfig(@RequestBody AcademicConfig config) {
        AcademicConfig existing = configRepo.findByAcademicYear(config.getAcademicYear()).orElse(new AcademicConfig());
        existing.setAcademicYear(config.getAcademicYear());
        existing.setDefaultMinCgpa(config.getDefaultMinCgpa());
        existing.setDefaultMaxBacklogs(config.getDefaultMaxBacklogs());
        existing.setMaxApplicationsPerStudent(config.getMaxApplicationsPerStudent());
        existing.setAllowWithdrawalBeforeTest(config.isAllowWithdrawalBeforeTest());
        existing.setActiveCycle(config.isActiveCycle());
        AcademicConfig saved = configRepo.save(existing);
        UserPrincipal current = SecurityUtils.getCurrentUser();
        auditRepo.save(AuditLog.of(current.getEmail(), current.getRole().name(), "user-service",
                "ACADEMIC_CONFIG_UPDATED", "Updated academic config for " + saved.getAcademicYear()));
        return ResponseEntity.ok(ApiResponse.ok("Academic configuration saved", saved));
    }

    // ---- Audit Logs ----
    @GetMapping("/audit-logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<AuditLog>>> listAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        Page<AuditLog> logs = auditRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                logs.getContent(), logs.getNumber(), logs.getSize(),
                logs.getTotalElements(), logs.getTotalPages(), logs.isLast())));
    }

    @PostMapping("/audit-logs")
    public ResponseEntity<ApiResponse<AuditLog>> recordAuditLog(@RequestBody AuditLogRequest req) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        AuditLog saved = auditRepo.save(AuditLog.of(current.getEmail(), current.getRole().name(),
                req.serviceName() != null ? req.serviceName() : "platform",
                req.action() != null ? req.action() : "EVENT",
                req.description() != null ? req.description() : ""));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Audit log recorded", saved));
    }
}
