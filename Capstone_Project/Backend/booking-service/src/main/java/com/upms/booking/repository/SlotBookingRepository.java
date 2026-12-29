package com.upms.booking.repository;

import com.upms.booking.entity.SlotBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SlotBookingRepository extends JpaRepository<SlotBooking, Long> {
    List<SlotBooking> findByStudentEmailIgnoreCaseOrderByBookedAtDesc(String email);
    boolean existsBySlotIdAndStudentEmailIgnoreCaseAndStatus(Long slotId, String email, String status);
    boolean existsByDriveIdAndStudentEmailIgnoreCaseAndStatus(Long driveId, String email, String status);
}
