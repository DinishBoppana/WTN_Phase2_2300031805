package com.upms.core.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "workflow_logs")
public class WorkflowLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String workflowType;

    @Column(nullable = false, length = 150)
    private String actorEmail;

    @Column(nullable = false, length = 30)
    private String outcome; // SUCCESS, BLOCKED, FAILED

    @Column(length = 500)
    private String details;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() { this.createdAt = Instant.now(); }

    public static WorkflowLog of(String type, String actor, String outcome, String details) {
        WorkflowLog l = new WorkflowLog();
        l.workflowType = type; l.actorEmail = actor; l.outcome = outcome; l.details = details;
        return l;
    }

    public Long getId() { return id; }
    public String getWorkflowType() { return workflowType; }
    public String getActorEmail() { return actorEmail; }
    public String getOutcome() { return outcome; }
    public String getDetails() { return details; }
    public Instant getCreatedAt() { return createdAt; }
}
