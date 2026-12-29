package com.upms.application.repository;

import com.upms.application.entity.PlacementApplication;
import com.upms.common.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<PlacementApplication, Long> {
    Optional<PlacementApplication> findByDriveIdAndStudentEmailIgnoreCase(Long driveId, String studentEmail);
    boolean existsByDriveIdAndStudentEmailIgnoreCase(Long driveId, String studentEmail);
    List<PlacementApplication> findByStudentEmailIgnoreCaseOrderByAppliedAtDesc(String studentEmail);
    List<PlacementApplication> findByDriveIdOrderByAppliedAtDesc(Long driveId);
    long countByStatus(ApplicationStatus status);

    @Query("""
        SELECT a FROM PlacementApplication a
        WHERE (:search = '' OR LOWER(a.studentName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(a.companyName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(a.driveTitle) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:status IS NULL OR a.status = :status)
          AND (:driveId IS NULL OR a.driveId = :driveId)
        """)
    Page<PlacementApplication> search(@Param("search") String search,
                                      @Param("status") ApplicationStatus status,
                                      @Param("driveId") Long driveId,
                                      Pageable pageable);
}
