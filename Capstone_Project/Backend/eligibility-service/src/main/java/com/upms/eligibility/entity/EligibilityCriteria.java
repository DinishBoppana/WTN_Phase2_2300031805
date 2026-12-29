package com.upms.eligibility.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "eligibility_criteria", indexes = {
        @Index(name = "idx_elig_drive", columnList = "driveId", unique = true)
})
public class EligibilityCriteria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long driveId;

    @Column(length = 160)
    private String driveTitle;

    @Column(nullable = false)
    private Double minCgpa = 6.0;

    @Column(length = 300)
    private String allowedDepartments = "CSE,IT,ECE,AIDS";

    private Integer graduationYear = 2027;

    @Column(nullable = false)
    private Integer maxBacklogs = 0;

    @Column(nullable = false)
    private Double minTenthPercent = 60.0;

    @Column(nullable = false)
    private Double minTwelfthPercent = 60.0;

    @Column(length = 400)
    private String requiredSkills = "";

    @Column(length = 500)
    private String additionalNotes = "";

    @Column(nullable = false)
    private boolean allowAlreadyPlaced = false;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    protected void touch() { this.updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }
    public String getDriveTitle() { return driveTitle; }
    public void setDriveTitle(String driveTitle) { this.driveTitle = driveTitle; }
    public Double getMinCgpa() { return minCgpa; }
    public void setMinCgpa(Double minCgpa) { this.minCgpa = minCgpa; }
    public String getAllowedDepartments() { return allowedDepartments; }
    public void setAllowedDepartments(String allowedDepartments) { this.allowedDepartments = allowedDepartments; }
    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }
    public Integer getMaxBacklogs() { return maxBacklogs; }
    public void setMaxBacklogs(Integer maxBacklogs) { this.maxBacklogs = maxBacklogs; }
    public Double getMinTenthPercent() { return minTenthPercent; }
    public void setMinTenthPercent(Double minTenthPercent) { this.minTenthPercent = minTenthPercent; }
    public Double getMinTwelfthPercent() { return minTwelfthPercent; }
    public void setMinTwelfthPercent(Double minTwelfthPercent) { this.minTwelfthPercent = minTwelfthPercent; }
    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }
    public String getAdditionalNotes() { return additionalNotes; }
    public void setAdditionalNotes(String additionalNotes) { this.additionalNotes = additionalNotes; }
    public boolean isAllowAlreadyPlaced() { return allowAlreadyPlaced; }
    public void setAllowAlreadyPlaced(boolean allowAlreadyPlaced) { this.allowAlreadyPlaced = allowAlreadyPlaced; }
    public Instant getUpdatedAt() { return updatedAt; }
}
