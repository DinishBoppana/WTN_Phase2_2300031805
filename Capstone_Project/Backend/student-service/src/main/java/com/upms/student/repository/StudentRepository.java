package com.upms.student.repository;

import com.upms.student.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmailIgnoreCase(String email);
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByRollNumberIgnoreCase(String rollNumber);
    List<Student> findByDepartmentIgnoreCase(String department);
    long countByPlacementStatus(String placementStatus);
    long countByDepartmentIgnoreCase(String department);
    long countByDepartmentIgnoreCaseAndPlacementStatus(String department, String placementStatus);

    @Query("""
        SELECT s FROM Student s
        WHERE (:search = '' OR LOWER(s.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(s.email) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(COALESCE(s.rollNumber, '')) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:dept = '' OR UPPER(s.department) = UPPER(:dept))
          AND (:status = '' OR UPPER(s.placementStatus) = UPPER(:status))
          AND (:minCgpa IS NULL OR s.cgpa >= :minCgpa)
        """)
    Page<Student> search(@Param("search") String search,
                         @Param("dept") String dept,
                         @Param("status") String status,
                         @Param("minCgpa") Double minCgpa,
                         Pageable pageable);
}
