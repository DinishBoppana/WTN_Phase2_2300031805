package com.upms.student.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "students", indexes = {
        @Index(name = "idx_student_email", columnList = "email", unique = true),
        @Index(name = "idx_student_roll", columnList = "rollNumber", unique = true),
        @Index(name = "idx_student_dept", columnList = "department"),
        @Index(name = "idx_student_cgpa", columnList = "cgpa"),
        @Index(name = "idx_student_year", columnList = "graduationYear")
})
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(unique = true, length = 40)
    private String rollNumber;

    @Column(length = 30)
    private String phone;

    @Column(length = 30)
    private String gender;

    @Column(length = 20)
    private String dateOfBirth;

    @Column(length = 255)
    private String address;

    @Column(nullable = false, length = 30)
    private String department = "CSE";

    @Column(length = 80)
    private String branch = "Computer Science";

    @Column(nullable = false)
    private Integer graduationYear = 2027;

    @Column(nullable = false)
    private Double cgpa = 0.0;

    @Column(nullable = false)
    private Double tenthPercent = 0.0;

    @Column(nullable = false)
    private Double twelfthPercent = 0.0;

    @Column(nullable = false)
    private Integer activeBacklogs = 0;

    @Column(nullable = false)
    private Integer historyOfBacklogs = 0;

    @Column(length = 500)
    private String skills = "";

    @Column(length = 500)
    private String certifications = "";

    @Column(length = 255)
    private String linkedinUrl;

    @Column(length = 255)
    private String githubUrl;

    @Column(length = 255)
    private String portfolioUrl;

    @Column(length = 30, nullable = false)
    private String placementStatus = "UNPLACED";

    @Column(length = 120)
    private String placedCompany;

    private Double placedPackageLpa;

    @Column(length = 255)
    private String resumeFileName;

    @Column(length = 500)
    private String resumeStoragePath;

    @Column(length = 100)
    private String resumeContentType;

    private Long resumeSizeBytes;
    private Instant resumeUploadedAt;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("semester ASC")
    private List<AcademicRecord> academicRecords = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() { this.updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }
    public Double getCgpa() { return cgpa; }
    public void setCgpa(Double cgpa) { this.cgpa = cgpa; }
    public Double getTenthPercent() { return tenthPercent; }
    public void setTenthPercent(Double tenthPercent) { this.tenthPercent = tenthPercent; }
    public Double getTwelfthPercent() { return twelfthPercent; }
    public void setTwelfthPercent(Double twelfthPercent) { this.twelfthPercent = twelfthPercent; }
    public Integer getActiveBacklogs() { return activeBacklogs; }
    public void setActiveBacklogs(Integer activeBacklogs) { this.activeBacklogs = activeBacklogs; }
    public Integer getHistoryOfBacklogs() { return historyOfBacklogs; }
    public void setHistoryOfBacklogs(Integer historyOfBacklogs) { this.historyOfBacklogs = historyOfBacklogs; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getCertifications() { return certifications; }
    public void setCertifications(String certifications) { this.certifications = certifications; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getPortfolioUrl() { return portfolioUrl; }
    public void setPortfolioUrl(String portfolioUrl) { this.portfolioUrl = portfolioUrl; }
    public String getPlacementStatus() { return placementStatus; }
    public void setPlacementStatus(String placementStatus) { this.placementStatus = placementStatus; }
    public String getPlacedCompany() { return placedCompany; }
    public void setPlacedCompany(String placedCompany) { this.placedCompany = placedCompany; }
    public Double getPlacedPackageLpa() { return placedPackageLpa; }
    public void setPlacedPackageLpa(Double placedPackageLpa) { this.placedPackageLpa = placedPackageLpa; }
    public String getResumeFileName() { return resumeFileName; }
    public void setResumeFileName(String resumeFileName) { this.resumeFileName = resumeFileName; }
    public String getResumeStoragePath() { return resumeStoragePath; }
    public void setResumeStoragePath(String resumeStoragePath) { this.resumeStoragePath = resumeStoragePath; }
    public String getResumeContentType() { return resumeContentType; }
    public void setResumeContentType(String resumeContentType) { this.resumeContentType = resumeContentType; }
    public Long getResumeSizeBytes() { return resumeSizeBytes; }
    public void setResumeSizeBytes(Long resumeSizeBytes) { this.resumeSizeBytes = resumeSizeBytes; }
    public Instant getResumeUploadedAt() { return resumeUploadedAt; }
    public void setResumeUploadedAt(Instant resumeUploadedAt) { this.resumeUploadedAt = resumeUploadedAt; }
    public List<AcademicRecord> getAcademicRecords() { return academicRecords; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
