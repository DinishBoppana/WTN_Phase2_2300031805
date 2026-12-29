package com.upms.notification.controller;

import com.upms.common.api.ApiResponse;
import com.upms.common.exception.ResourceNotFoundException;
import com.upms.common.security.SecurityUtils;
import com.upms.common.security.UserPrincipal;
import com.upms.notification.entity.Notification;
import com.upms.notification.repository.NotificationRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationRepository repo;

    public NotificationController(NotificationRepository repo) {
        this.repo = repo;
    }

    public record SendNotificationRequest(
            @NotBlank String recipientEmail,
            @NotBlank String title,
            @NotBlank String message,
            String category
    ) {}

    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<List<Notification>>> myNotifications() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(
                repo.findByRecipientEmailIgnoreCaseOrRecipientEmailIgnoreCaseOrderByCreatedAtDesc(current.getEmail(), "ALL")));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> unreadCount() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        long count = repo.findByRecipientEmailIgnoreCaseOrRecipientEmailIgnoreCaseOrderByCreatedAtDesc(current.getEmail(), "ALL")
                .stream().filter(n -> !n.isReadFlag()).count();
        return ResponseEntity.ok(ApiResponse.ok(Map.of("unreadCount", count)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<List<Notification>>> allNotifications() {
        return ResponseEntity.ok(ApiResponse.ok(repo.findAll()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<Notification>> send(@Valid @RequestBody SendNotificationRequest req) {
        Notification n = new Notification();
        n.setRecipientEmail(req.recipientEmail().equalsIgnoreCase("ALL") ? "ALL" : req.recipientEmail().toLowerCase());
        n.setTitle(req.title());
        n.setMessage(req.message());
        n.setCategory(req.category() != null ? req.category().toUpperCase() : "GENERAL");
        n.setChannel("BOTH");
        n.setDeliveryStatus("DELIVERED");
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Notification sent", repo.save(n)));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Notification>> markRead(@PathVariable Long id) {
        Notification n = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        n.setReadFlag(true);
        return ResponseEntity.ok(ApiResponse.ok("Marked as read", repo.save(n)));
    }

    @PostMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<Void>> markAllRead() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        List<Notification> list = repo.findByRecipientEmailIgnoreCaseOrRecipientEmailIgnoreCaseOrderByCreatedAtDesc(current.getEmail(), "ALL");
        list.forEach(n -> n.setReadFlag(true));
        repo.saveAll(list);
        return ResponseEntity.ok(ApiResponse.ok("All notifications marked as read", null));
    }
}
