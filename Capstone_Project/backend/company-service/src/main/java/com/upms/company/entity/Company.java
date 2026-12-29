package com.upms.company.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "companies", indexes = {
        @Index(name = "idx_company_name", columnList = "name"),
        @Index(name = "idx_company_status", columnList = "approvalStatus"),
        @Index(name = "idx_company_recruiter", columnList = "recruiterEmail")
})
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(nullable = false, length = 80)
    private String industry;

    @Column(nullable = false, length = 120)
    private String location;

    @Column(length = 255)
    private String website;

    @Column(length = 1200)
    private String description;

    @Column(length = 120)
    private String recruiterName;

    @Column(nullable = false, length = 150)
    private String recruiterEmail;

    @Column(length = 30)
    private String recruiterPhone;

    @Column(length = 80)
    private String companySize;

    @Column(nullable = false, length = 30)
    private String approvalStatus = "PENDING"; // PENDING, APPROVED, REJECTED, SUSPENDED

    private String approvalRemarks;
    private String approvedBy;
    private Instant approvedAt;

    @Column(nullable = false)
    private Integer totalHires = 0;

    @Column(nullable = false)
    private Integer drivesConducted = 0;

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
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getRecruiterName() { return recruiterName; }
    public void setRecruiterName(String recruiterName) { this.recruiterName = recruiterName; }
    public String getRecruiterEmail() { return recruiterEmail; }
    public void setRecruiterEmail(String recruiterEmail) { this.recruiterEmail = recruiterEmail; }
    public String getRecruiterPhone() { return recruiterPhone; }
    public void setRecruiterPhone(String recruiterPhone) { this.recruiterPhone = recruiterPhone; }
    public String getCompanySize() { return companySize; }
    public void setCompanySize(String companySize) { this.companySize = companySize; }
    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
    public String getApprovalRemarks() { return approvalRemarks; }
    public void setApprovalRemarks(String approvalRemarks) { this.approvalRemarks = approvalRemarks; }
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    public Instant getApprovedAt() { return approvedAt; }
    public void setApprovedAt(Instant approvedAt) { this.approvedAt = approvedAt; }
    public Integer getTotalHires() { return totalHires; }
    public void setTotalHires(Integer totalHires) { this.totalHires = totalHires; }
    public Integer getDrivesConducted() { return drivesConducted; }
    public void setDrivesConducted(Integer drivesConducted) { this.drivesConducted = drivesConducted; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
