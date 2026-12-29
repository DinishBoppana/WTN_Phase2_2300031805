package com.upms.booking.repository;

import com.upms.booking.entity.InterviewSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InterviewSlotRepository extends JpaRepository<InterviewSlot, Long> {
    List<InterviewSlot> findByActiveTrueOrderBySlotTimeAsc();
    List<InterviewSlot> findByDriveIdAndActiveTrueOrderBySlotTimeAsc(Long driveId);
}
