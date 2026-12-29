package com.upms.payment.controller;

import com.upms.common.api.ApiResponse;
import com.upms.common.security.SecurityUtils;
import com.upms.common.security.UserPrincipal;
import com.upms.payment.entity.PaymentRecord;
import com.upms.payment.repository.PaymentRecordRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentRecordRepository repo;

    public PaymentController(PaymentRecordRepository repo) {
        this.repo = repo;
    }

    public record PaymentRequest(Long driveId, @NotBlank String purpose, @NotNull @DecimalMin("0.0") Double amount, String currency) {}

    @PostMapping("/sandbox")
    public ResponseEntity<ApiResponse<PaymentRecord>> processSandboxPayment(@Valid @RequestBody PaymentRequest req) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        PaymentRecord pr = new PaymentRecord();
        pr.setTransactionRef("TXN-SBX-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        pr.setDriveId(req.driveId());
        pr.setPurpose(req.purpose());
        pr.setPayerEmail(current.getEmail());
        pr.setPayerName(current.getFullName());
        pr.setAmount(req.amount());
        pr.setCurrency(req.currency() != null ? req.currency() : "INR");
        pr.setMode("SANDBOX");
        pr.setStatus(req.amount() <= 0.0 ? "WAIVED" : "SANDBOX_PAID");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(req.amount() <= 0.0 ? "Zero-fee drive waived" : "Sandbox payment recorded", repo.save(pr)));
    }

    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<List<PaymentRecord>>> myPayments() {
        return ResponseEntity.ok(ApiResponse.ok(
                repo.findByPayerEmailIgnoreCaseOrderByCreatedAtDesc(SecurityUtils.getCurrentUser().getEmail())));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<List<PaymentRecord>>> allPayments() {
        return ResponseEntity.ok(ApiResponse.ok(repo.findAllByOrderByCreatedAtDesc()));
    }
}
