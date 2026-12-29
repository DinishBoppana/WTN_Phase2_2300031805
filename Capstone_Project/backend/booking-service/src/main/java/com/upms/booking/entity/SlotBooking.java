package com.upms.booking.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "drive_registrations",
        uniqueConstraints = @UniqueConstraint(name = "uk_slot_student", columnNames = {"slotId", "studentEmail"}),
        indexes = {
                @Index(name = "idx_booking_student", columnList = "studentEmail"),
                @Index(name = "idx_booking_drive", columnList = "driveId")
        })
public class SlotBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long slotId;

    @Column(nullable = false)
    private Long driveId;

    @Column(nullable = false, length = 150)
    private String driveTitle;

    @Column(nullable = false, length = 120)
    private String companyName;

    @Column(nullable = false, length = 150)
    private String studentEmail;

    @Column(nullable = false, length = 120)
    private String studentName;

    @Column(nullable = false, length = 30)
    private String status = "CONFIRMED"; // CONFIRMED, CANCELLED

    @Column(nullable = false, length = 40)
    private String bookingRef;

    @Column(nullable = false, updatable = false)
    private Instant bookedAt;

    @PrePersist
    protected void onCreate() { this.bookedAt = Instant.now(); }

    public Long getId() { return id; }
    public Long getSlotId() { return slotId; }
    public void setSlotId(Long slotId) { this.slotId = slotId; }
    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }
    public String getDriveTitle() { return driveTitle; }
    public void setDriveTitle(String driveTitle) { this.driveTitle = driveTitle; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getBookingRef() { return bookingRef; }
    public void setBookingRef(String bookingRef) { this.bookingRef = bookingRef; }
    public Instant getBookedAt() { return bookedAt; }
}
