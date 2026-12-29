package com.upms.placement.repository;

import com.upms.placement.entity.PlacementDrive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, Long> {
    List<PlacementDrive> findByCompanyId(Long companyId);
    List<PlacementDrive> findByRecruiterEmailIgnoreCase(String email);
    List<PlacementDrive> findByStatusIgnoreCase(String status);
    long countByStatusIgnoreCase(String status);

    @Query("""
        SELECT d FROM PlacementDrive d
        WHERE (:search = '' OR LOWER(d.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(d.companyName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(d.jobRole) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:status = '' OR UPPER(d.status) = UPPER(:status))
        """)
    Page<PlacementDrive> search(@Param("search") String search, @Param("status") String status, Pageable pageable);
}
