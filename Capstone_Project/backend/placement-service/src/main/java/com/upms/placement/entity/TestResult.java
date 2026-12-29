package com.upms.placement.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "test_results", indexes = {
        @Index(name = "idx_test_drive", columnList = "driveId"),
        @Index(name = "idx_test_student", columnList = "studentEmail")
})
public class TestResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long driveId;

    @Column(nullable = false, length = 150)
    private String driveTitle;

    @Column(nullable = false)
    private Long studentId;

    @Column(nullable = false, length = 150)
    private String studentEmail;

    @Column(nullable = false, length = 120)
    private String studentName;

    private Long applicationId;

    @Column(nullable = false, length = 40)
    private String testType; // APTITUDE, TECHNICAL, CODING

    @Column(nullable = false)
    private Double score;

    @Column(nullable = false)
    private Double maxScore = 100.0;

    @Column(nullable = false, length = 20)
    private String resultStatus; // PASSED, FAILED, ABSENT

    @Column(length = 500)
    private String remarks;

    private String evaluatedBy;

    @Column(nullable = false, updatable = false)
    private Instant evaluatedAt;

    @PrePersist
    protected void onCreate() { this.evaluatedAt = Instant.now(); }

    public Long getId() { return id; }
    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }
    public String getDriveTitle() { return driveTitle; }
    public void setDriveTitle(String driveTitle) { this.driveTitle = driveTitle; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }
    public String getTestType() { return testType; }
    public void setTestType(String testType) { this.testType = testType; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
    public Double getMaxScore() { return maxScore; }
    public void setMaxScore(Double maxScore) { this.maxScore = maxScore; }
    public String getResultStatus() { return resultStatus; }
    public void setResultStatus(String resultStatus) { this.resultStatus = resultStatus; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getEvaluatedBy() { return evaluatedBy; }
    public void setEvaluatedBy(String evaluatedBy) { this.evaluatedBy = evaluatedBy; }
    public Instant getEvaluatedAt() { return evaluatedAt; }
}
