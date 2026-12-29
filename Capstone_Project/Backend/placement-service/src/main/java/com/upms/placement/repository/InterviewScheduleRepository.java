package com.upms.placement.repository;

import com.upms.placement.entity.InterviewSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InterviewScheduleRepository extends JpaRepository<InterviewSchedule, Long> {
    List<InterviewSchedule> findByDriveIdOrderByScheduledAtAsc(Long driveId);
    List<InterviewSchedule> findByStudentEmailIgnoreCaseOrderByScheduledAtAsc(String email);
    List<InterviewSchedule> findAllByOrderByScheduledAtAsc();
}
