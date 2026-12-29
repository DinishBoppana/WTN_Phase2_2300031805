package com.upms.payment.repository;

import com.upms.payment.entity.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {
    List<PaymentRecord> findByPayerEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    List<PaymentRecord> findAllByOrderByCreatedAtDesc();
}
