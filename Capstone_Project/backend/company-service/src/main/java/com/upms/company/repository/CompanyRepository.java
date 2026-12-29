package com.upms.company.repository;

import com.upms.company.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    List<Company> findByRecruiterEmailIgnoreCase(String email);
    List<Company> findByApprovalStatusIgnoreCase(String status);
    long countByApprovalStatusIgnoreCase(String status);

    @Query("""
        SELECT c FROM Company c
        WHERE (:search = '' OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.industry) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.location) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:status = '' OR UPPER(c.approvalStatus) = UPPER(:status))
        """)
    Page<Company> search(@Param("search") String search, @Param("status") String status, Pageable pageable);
}
