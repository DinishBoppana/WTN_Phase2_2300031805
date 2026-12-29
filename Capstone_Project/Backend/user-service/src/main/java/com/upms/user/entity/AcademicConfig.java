package com.upms.user.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "academic_configs")
public class AcademicConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String academicYear;

    @Column(nullable = false)
    private double defaultMinCgpa = 6.0;

    @Column(nullable = false)
    private int defaultMaxBacklogs = 0;

    @Column(nullable = false)
    private int maxApplicationsPerStudent = 15;

    @Column(nullable = false)
    private boolean allowWithdrawalBeforeTest = true;

    @Column(nullable = false)
    private boolean activeCycle = true;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    protected void touch() { this.updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public double getDefaultMinCgpa() { return defaultMinCgpa; }
    public void setDefaultMinCgpa(double defaultMinCgpa) { this.defaultMinCgpa = defaultMinCgpa; }
    public int getDefaultMaxBacklogs() { return defaultMaxBacklogs; }
    public void setDefaultMaxBacklogs(int defaultMaxBacklogs) { this.defaultMaxBacklogs = defaultMaxBacklogs; }
    public int getMaxApplicationsPerStudent() { return maxApplicationsPerStudent; }
    public void setMaxApplicationsPerStudent(int maxApplicationsPerStudent) { this.maxApplicationsPerStudent = maxApplicationsPerStudent; }
    public boolean isAllowWithdrawalBeforeTest() { return allowWithdrawalBeforeTest; }
    public void setAllowWithdrawalBeforeTest(boolean allowWithdrawalBeforeTest) { this.allowWithdrawalBeforeTest = allowWithdrawalBeforeTest; }
    public boolean isActiveCycle() { return activeCycle; }
    public void setActiveCycle(boolean activeCycle) { this.activeCycle = activeCycle; }
    public Instant getUpdatedAt() { return updatedAt; }
}
