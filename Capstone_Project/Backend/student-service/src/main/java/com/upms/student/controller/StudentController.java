package com.upms.student.controller;

import com.upms.common.api.ApiResponse;
import com.upms.common.api.PageResponse;
import com.upms.common.enums.Role;
import com.upms.common.exception.BadRequestException;
import com.upms.common.exception.ConflictException;
import com.upms.common.exception.ForbiddenException;
import com.upms.common.exception.ResourceNotFoundException;
import com.upms.common.security.SecurityUtils;
import com.upms.common.security.UserPrincipal;
import com.upms.student.entity.AcademicRecord;
import com.upms.student.entity.Student;
import com.upms.student.repository.StudentRepository;
import com.upms.student.service.StudentEvents;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {
    private static final Set<String> ALLOWED_EXT = Set.of(".pdf", ".doc", ".docx");
    private static final long MAX_BYTES = 5 * 1024 * 1024L;

    private final StudentRepository studentRepo;
    private final StudentEvents studentEvents;
    private final Path resumesDir;

    public StudentController(StudentRepository studentRepo, StudentEvents studentEvents,
                             @Value("${upms.storage.resumes-dir:./uploads/resumes}") String resumesDir) {
        this.studentRepo = studentRepo;
        this.studentEvents = studentEvents;
        this.resumesDir = Paths.get(resumesDir).toAbsolutePath().normalize();
    }

    public record StudentUpdateRequest(
            String fullName, String rollNumber, String phone, String gender, String dateOfBirth,
            String address, String department, String branch, Integer graduationYear,
            @DecimalMin("0.0") @DecimalMax("10.0") Double cgpa,
            @DecimalMin("0.0") @DecimalMax("100.0") Double tenthPercent,
            @DecimalMin("0.0") @DecimalMax("100.0") Double twelfthPercent,
            @Min(0) Integer activeBacklogs, @Min(0) Integer historyOfBacklogs,
            String skills, String certifications,
            String linkedinUrl, String githubUrl, String portfolioUrl
    ) {}

    public record AcademicRecordRequest(
            @NotNull @Min(1) Integer semester,
            @NotNull @DecimalMin("0.0") @DecimalMax("10.0") Double sgpa,
            @NotNull @Min(1) Integer credits,
            @Min(0) Integer backlogs,
            String academicYear
    ) {}

    public record PlacementMarkRequest(String status, String companyName, Double packageLpa) {}

    @GetMapping("/me")
    @Transactional
    public ResponseEntity<ApiResponse<Student>> getMyProfile() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        Student s = studentRepo.findByEmailIgnoreCase(current.getEmail())
                .orElseGet(() -> {
                    Student created = new Student();
                    created.setUserId(current.getUserId());
                    created.setEmail(current.getEmail());
                    created.setFullName(current.getFullName());
                    created.setDepartment("CSE");
                    created.setGraduationYear(2027);
                    created.setPlacementStatus("UNPLACED");
                    return studentRepo.save(created);
                });
        return ResponseEntity.ok(ApiResponse.ok(s));
    }

    @PutMapping("/me")
    @Transactional
    public ResponseEntity<ApiResponse<Student>> updateMyProfile(@Valid @RequestBody StudentUpdateRequest req) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        Student s = studentRepo.findByEmailIgnoreCase(current.getEmail())
                .orElseGet(() -> {
                    Student created = new Student();
                    created.setUserId(current.getUserId());
                    created.setEmail(current.getEmail());
                    created.setFullName(current.getFullName());
                    return created;
                });
        applyUpdates(s, req);
        s = studentRepo.save(s);
        studentEvents.publishProfileUpdated(s);
        return ResponseEntity.ok(ApiResponse.ok("Student profile updated successfully", s));
    }

    @PostMapping("/me/academics")
    @Transactional
    public ResponseEntity<ApiResponse<Student>> addOrUpdateAcademic(@Valid @RequestBody AcademicRecordRequest req) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        Student s = studentRepo.findByEmailIgnoreCase(current.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Complete student profile first"));

        AcademicRecord rec = s.getAcademicRecords().stream()
                .filter(a -> Objects.equals(a.getSemester(), req.semester()))
                .findFirst()
                .orElseGet(() -> {
                    AcademicRecord nr = new AcademicRecord();
                    nr.setStudent(s);
                    nr.setSemester(req.semester());
                    s.getAcademicRecords().add(nr);
                    return nr;
                });
        rec.setSgpa(req.sgpa());
        rec.setCredits(req.credits());
        rec.setBacklogs(req.backlogs() != null ? req.backlogs() : 0);
        rec.setAcademicYear(req.academicYear());

        recalculateCgpa(s);
        Student saved = studentRepo.save(s);
        studentEvents.publishProfileUpdated(saved);
        return ResponseEntity.ok(ApiResponse.ok("Academic record saved and CGPA recalculated", saved));
    }

    @PostMapping(value = "/me/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<ApiResponse<Student>> uploadResume(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a resume file to upload");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BadRequestException("Resume file size must not exceed 5 MB");
        }
        String original = Objects.requireNonNullElse(file.getOriginalFilename(), "resume.pdf");
        String lower = original.toLowerCase();
        String ext = ALLOWED_EXT.stream().filter(lower::endsWith).findFirst()
                .orElseThrow(() -> new BadRequestException("Only PDF, DOC, and DOCX files are allowed"));

        UserPrincipal current = SecurityUtils.getCurrentUser();
        Student s = studentRepo.findByEmailIgnoreCase(current.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        Files.createDirectories(resumesDir);
        if (s.getResumeStoragePath() != null) {
            try { Files.deleteIfExists(Paths.get(s.getResumeStoragePath())); } catch (IOException ignored) {}
        }

        String safeFile = "student_" + s.getId() + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;
        Path target = resumesDir.resolve(safeFile).normalize();
        if (!target.startsWith(resumesDir)) {
            throw new BadRequestException("Invalid file path");
        }
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        s.setResumeFileName(original.replaceAll("[^a-zA-Z0-9._-]", "_"));
        s.setResumeStoragePath(target.toString());
        s.setResumeContentType(file.getContentType());
        s.setResumeSizeBytes(file.getSize());
        s.setResumeUploadedAt(Instant.now());
        s = studentRepo.save(s);
        return ResponseEntity.ok(ApiResponse.ok("Resume uploaded successfully", s));
    }

    @GetMapping("/{id}/resume")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id) throws IOException {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        Student s = studentRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (current.getRole() == Role.STUDENT && !s.getEmail().equalsIgnoreCase(current.getEmail())) {
            throw new ForbiddenException("You can only download your own resume");
        }
        if (s.getResumeStoragePath() == null) {
            throw new ResourceNotFoundException("No resume uploaded for this student");
        }
        Path path = Paths.get(s.getResumeStoragePath()).normalize();
        if (!path.startsWith(resumesDir) || !Files.exists(path)) {
            throw new ResourceNotFoundException("Resume file not found on storage");
        }
        Resource resource = new UrlResource(path.toUri());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + s.getResumeFileName() + "\"")
                .contentType(MediaType.parseMediaType(
                        s.getResumeContentType() != null ? s.getResumeContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE))
                .body(resource);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<PageResponse<Student>>> listStudents(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String department,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(required = false) Double minCgpa,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "cgpa") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Sort sort = "asc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Page<Student> result = studentRepo.search(search.trim(), department.trim(), status.trim(), minCgpa,
                PageRequest.of(page, size, sort));
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.isLast())));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<List<Student>>> getAllStudents() {
        return ResponseEntity.ok(ApiResponse.ok(studentRepo.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Student>> getStudent(@PathVariable Long id) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        Student s = studentRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
        if (current.getRole() == Role.STUDENT && !s.getEmail().equalsIgnoreCase(current.getEmail())) {
            throw new ForbiddenException("Access denied to another student's profile");
        }
        return ResponseEntity.ok(ApiResponse.ok(s));
    }

    @GetMapping("/by-email")
    public ResponseEntity<ApiResponse<Student>> getByEmail(@RequestParam String email) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current.getRole() == Role.STUDENT && !email.equalsIgnoreCase(current.getEmail())) {
            throw new ForbiddenException("Access denied");
        }
        return ResponseEntity.ok(ApiResponse.ok(studentRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found for email: " + email))));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER')")
    @Transactional
    public ResponseEntity<ApiResponse<Student>> adminUpdateStudent(@PathVariable Long id,
                                                                   @Valid @RequestBody StudentUpdateRequest req) {
        Student s = studentRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
        applyUpdates(s, req);
        s = studentRepo.save(s);
        studentEvents.publishProfileUpdated(s);
        return ResponseEntity.ok(ApiResponse.ok("Student updated", s));
    }

    @PatchMapping("/{id}/placement-status")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    @Transactional
    public ResponseEntity<ApiResponse<Student>> updatePlacementStatus(@PathVariable Long id,
                                                                      @RequestBody PlacementMarkRequest req) {
        Student s = studentRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
        s.setPlacementStatus(req.status() != null ? req.status() : "PLACED");
        if (req.companyName() != null) s.setPlacedCompany(req.companyName());
        if (req.packageLpa() != null) s.setPlacedPackageLpa(req.packageLpa());
        return ResponseEntity.ok(ApiResponse.ok("Placement status updated", studentRepo.save(s)));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> stats() {
        List<Student> all = studentRepo.findAll();
        long placed = all.stream().filter(s -> "PLACED".equalsIgnoreCase(s.getPlacementStatus())).count();
        Map<String, Map<String, Long>> byDept = new LinkedHashMap<>();
        for (Student s : all) {
            String d = s.getDepartment() == null ? "OTHER" : s.getDepartment().toUpperCase();
            byDept.computeIfAbsent(d, k -> new LinkedHashMap<>(Map.of("total", 0L, "placed", 0L)));
            byDept.get(d).put("total", byDept.get(d).get("total") + 1);
            if ("PLACED".equalsIgnoreCase(s.getPlacementStatus())) {
                byDept.get(d).put("placed", byDept.get(d).get("placed") + 1);
            }
        }
        double avgCgpa = all.isEmpty() ? 0.0 : all.stream().mapToDouble(Student::getCgpa).average().orElse(0.0);
        double avgPkg = all.stream().filter(s -> s.getPlacedPackageLpa() != null && s.getPlacedPackageLpa() > 0)
                .mapToDouble(Student::getPlacedPackageLpa).average().orElse(0.0);
        double maxPkg = all.stream().filter(s -> s.getPlacedPackageLpa() != null)
                .mapToDouble(Student::getPlacedPackageLpa).max().orElse(0.0);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalStudents", all.size());
        result.put("placedStudents", placed);
        result.put("unplacedStudents", all.size() - placed);
        result.put("placementRate", all.isEmpty() ? 0.0 : Math.round((placed * 1000.0) / all.size()) / 10.0);
        result.put("averageCgpa", Math.round(avgCgpa * 100.0) / 100.0);
        result.put("averagePackageLpa", Math.round(avgPkg * 100.0) / 100.0);
        result.put("highestPackageLpa", maxPkg);
        result.put("departmentBreakdown", byDept);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    private void applyUpdates(Student s, StudentUpdateRequest req) {
        if (req.rollNumber() != null && !req.rollNumber().isBlank()) {
            studentRepo.findByRollNumberIgnoreCase(req.rollNumber().trim())
                    .filter(other -> !Objects.equals(other.getId(), s.getId()))
                    .ifPresent(other -> { throw new ConflictException("Roll number already assigned"); });
            s.setRollNumber(req.rollNumber().trim().toUpperCase());
        }
        if (req.fullName() != null && !req.fullName().isBlank()) s.setFullName(req.fullName().trim());
        if (req.phone() != null) s.setPhone(req.phone().trim());
        if (req.gender() != null) s.setGender(req.gender().trim());
        if (req.dateOfBirth() != null) s.setDateOfBirth(req.dateOfBirth().trim());
        if (req.address() != null) s.setAddress(req.address().trim());
        if (req.department() != null && !req.department().isBlank()) s.setDepartment(req.department().trim().toUpperCase());
        if (req.branch() != null) s.setBranch(req.branch().trim());
        if (req.graduationYear() != null) s.setGraduationYear(req.graduationYear());
        if (req.cgpa() != null) s.setCgpa(req.cgpa());
        if (req.tenthPercent() != null) s.setTenthPercent(req.tenthPercent());
        if (req.twelfthPercent() != null) s.setTwelfthPercent(req.twelfthPercent());
        if (req.activeBacklogs() != null) s.setActiveBacklogs(req.activeBacklogs());
        if (req.historyOfBacklogs() != null) s.setHistoryOfBacklogs(req.historyOfBacklogs());
        if (req.skills() != null) s.setSkills(req.skills());
        if (req.certifications() != null) s.setCertifications(req.certifications());
        if (req.linkedinUrl() != null) s.setLinkedinUrl(req.linkedinUrl());
        if (req.githubUrl() != null) s.setGithubUrl(req.githubUrl());
        if (req.portfolioUrl() != null) s.setPortfolioUrl(req.portfolioUrl());
    }

    private void recalculateCgpa(Student s) {
        if (s.getAcademicRecords().isEmpty()) return;
        int totalCredits = 0;
        double weighted = 0.0;
        int backlogs = 0;
        for (AcademicRecord r : s.getAcademicRecords()) {
            totalCredits += r.getCredits();
            weighted += r.getSgpa() * r.getCredits();
            backlogs += r.getBacklogs();
        }
        if (totalCredits > 0) {
            s.setCgpa(Math.round((weighted / totalCredits) * 100.0) / 100.0);
        }
        s.setActiveBacklogs(backlogs);
    }
}
