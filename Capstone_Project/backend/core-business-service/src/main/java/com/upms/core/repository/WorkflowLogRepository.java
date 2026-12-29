package com.upms.core.repository;

import com.upms.core.entity.WorkflowLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkflowLogRepository extends JpaRepository<WorkflowLog, Long> {
    List<WorkflowLog> findTop50ByOrderByCreatedAtDesc();
}
