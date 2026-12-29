package com.upms.user.repository;

import com.upms.user.entity.AcademicConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AcademicConfigRepository extends JpaRepository<AcademicConfig, Long> {
    Optional<AcademicConfig> findByAcademicYear(String academicYear);
    Optional<AcademicConfig> findFirstByActiveCycleTrue();
}
