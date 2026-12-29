package com.upms.application.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.upms.common.enums.ApplicationStatus;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "application_status_history")
public class ApplicationStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    @JsonIgnore
    private PlacementApplication application;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private ApplicationStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ApplicationStatus toStatus;

    @Column(nullable = false, length = 150)
    private String changedBy;

    @Column(length = 400)
    private String notes;

    @Column(nullable = false, updatable = false)
    private Instant changedAt;

    @PrePersist
    protected void onCreate() { this.changedAt = Instant.now(); }

    public Long getId() { return id; }
    public PlacementApplication getApplication() { return application; }
    public void setApplication(PlacementApplication application) { this.application = application; }
    public ApplicationStatus getFromStatus() { return fromStatus; }
    public void setFromStatus(ApplicationStatus fromStatus) { this.fromStatus = fromStatus; }
    public ApplicationStatus getToStatus() { return toStatus; }
    public void setToStatus(ApplicationStatus toStatus) { this.toStatus = toStatus; }
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getChangedAt() { return changedAt; }
}
