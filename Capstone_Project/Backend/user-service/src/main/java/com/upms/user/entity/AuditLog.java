package com.upms.user.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_service", columnList = "serviceName"),
        @Index(name = "idx_audit_created", columnList = "createdAt")
})
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String actorEmail;

    @Column(nullable = false, length = 40)
    private String actorRole;

    @Column(nullable = false, length = 60)
    private String serviceName;

    @Column(nullable = false, length = 80)
    private String action;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() { this.createdAt = Instant.now(); }

    public static AuditLog of(String actorEmail, String actorRole, String serviceName, String action, String description) {
        AuditLog l = new AuditLog();
        l.actorEmail = actorEmail;
        l.actorRole = actorRole;
        l.serviceName = serviceName;
        l.action = action;
        l.description = description;
        return l;
    }

    public Long getId() { return id; }
    public String getActorEmail() { return actorEmail; }
    public String getActorRole() { return actorRole; }
    public String getServiceName() { return serviceName; }
    public String getAction() { return action; }
    public String getDescription() { return description; }
    public Instant getCreatedAt() { return createdAt; }
}
