package com.upms.placement.repository;

import com.upms.placement.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findByDriveIdOrderByEvaluatedAtDesc(Long driveId);
    List<TestResult> findByStudentEmailIgnoreCaseOrderByEvaluatedAtDesc(String email);
    List<TestResult> findAllByOrderByEvaluatedAtDesc();
}
