package com.upms.auth.repository;

import com.upms.auth.entity.AuthAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthAuditLogRepository extends JpaRepository<AuthAuditLog, Long> {
    Page<AuthAuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
