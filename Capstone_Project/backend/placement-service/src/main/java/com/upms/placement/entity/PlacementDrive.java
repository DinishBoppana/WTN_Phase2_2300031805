package com.upms.placement.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "placement_drives", indexes = {
        @Index(name = "idx_drive_company", columnList = "companyId"),
        @Index(name = "idx_drive_status", columnList = "status"),
        @Index(name = "idx_drive_deadline", columnList = "applicationDeadline")
})
public class PlacementDrive {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long companyId;

    @Column(nullable = false, length = 150)
    private String companyName;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 120)
    private String jobRole;

    @Column(length = 2000)
    private String jobDescription;

    @Column(nullable = false)
    private Double packageLpa;

    @Column(length = 120)
    private String location;

    @Column(length = 40)
    private String employmentType = "FULL_TIME"; // FULL_TIME, INTERNSHIP, PPO

    private LocalDate applicationDeadline;
    private LocalDate driveDate;

    @Column(length = 500)
    private String recruitmentRounds = "Aptitude Test, Technical Test, Technical Interview, HR Interview";

    @Column(nullable = false, length = 30)
    private String status = "DRAFT"; // DRAFT, PUBLISHED, ONGOING, COMPLETED, CLOSED

    @Column(nullable = false)
    private Double registrationFee = 0.0; // Configurable optional fee (0 = free)

    private String recruiterEmail;
    private Integer vacancies = 10;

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
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public Double getPackageLpa() { return packageLpa; }
    public void setPackageLpa(Double packageLpa) { this.packageLpa = packageLpa; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }
    public LocalDate getApplicationDeadline() { return applicationDeadline; }
    public void setApplicationDeadline(LocalDate applicationDeadline) { this.applicationDeadline = applicationDeadline; }
    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }
    public String getRecruitmentRounds() { return recruitmentRounds; }
    public void setRecruitmentRounds(String recruitmentRounds) { this.recruitmentRounds = recruitmentRounds; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getRegistrationFee() { return registrationFee; }
    public void setRegistrationFee(Double registrationFee) { this.registrationFee = registrationFee; }
    public String getRecruiterEmail() { return recruiterEmail; }
    public void setRecruiterEmail(String recruiterEmail) { this.recruiterEmail = recruiterEmail; }
    public Integer getVacancies() { return vacancies; }
    public void setVacancies(Integer vacancies) { this.vacancies = vacancies; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
