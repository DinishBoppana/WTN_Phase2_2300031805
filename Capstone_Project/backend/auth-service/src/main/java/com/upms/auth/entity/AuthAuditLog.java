package com.upms.auth.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "auth_audit_logs", indexes = {
        @Index(name = "idx_auth_audit_user", columnList = "actorEmail"),
        @Index(name = "idx_auth_audit_time", columnList = "createdAt")
})
public class AuthAuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String actorEmail;

    @Column(nullable = false, length = 64)
    private String action;

    @Column(nullable = false, length = 255)
    private String details;

    @Column(length = 64)
    private String ipAddress;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public static AuthAuditLog of(String actorEmail, String action, String details, String ipAddress) {
        AuthAuditLog log = new AuthAuditLog();
        log.actorEmail = actorEmail;
        log.action = action;
        log.details = details;
        log.ipAddress = ipAddress;
        return log;
    }

    public Long getId() { return id; }
    public String getActorEmail() { return actorEmail; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
    public String getIpAddress() { return ipAddress; }
    public Instant getCreatedAt() { return createdAt; }
}
