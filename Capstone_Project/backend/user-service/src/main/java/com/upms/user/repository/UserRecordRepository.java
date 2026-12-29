package com.upms.user.repository;

import com.upms.common.enums.Role;
import com.upms.user.entity.UserRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRecordRepository extends JpaRepository<UserRecord, Long> {
    Optional<UserRecord> findByEmailIgnoreCase(String email);
    Optional<UserRecord> findByAuthUserId(Long authUserId);
    Page<UserRecord> findByRole(Role role, Pageable pageable);
    Page<UserRecord> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email, Pageable pageable);
    long countByRole(Role role);
}
