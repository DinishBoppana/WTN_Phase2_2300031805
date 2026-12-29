package com.upms.auth.controller;

import com.upms.auth.dto.AuthDtos.*;
import com.upms.auth.entity.AuthAuditLog;
import com.upms.auth.service.AuthService;
import com.upms.common.api.ApiResponse;
import com.upms.common.api.PageResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> register(@Valid @RequestBody RegisterRequest request,
                                                                   HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Account registered successfully",
                        authService.register(request, http.getRemoteAddr())));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> login(@Valid @RequestBody LoginRequest request,
                                                                HttpServletRequest http) {
        return ResponseEntity.ok(ApiResponse.ok("Login successful",
                authService.login(request, http.getRemoteAddr())));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Token refreshed", authService.refresh(request)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestBody(required = false) RefreshRequest request,
                                                    HttpServletRequest http) {
        authService.logout(request != null ? request.refreshToken() : null, http.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("Logged out successfully", null));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                                            HttpServletRequest http) {
        authService.changePassword(request, http.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("Password updated successfully", null));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthUserView>> me() {
        return ResponseEntity.ok(ApiResponse.ok(authService.getCurrentProfile()));
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<PageResponse<AuthUserView>>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(authService.listUsers(page, size)));
    }

    @PatchMapping("/users/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AuthUserView>> updateStatus(@PathVariable Long id,
                                                                  @RequestBody UserStatusRequest request,
                                                                  HttpServletRequest http) {
        return ResponseEntity.ok(ApiResponse.ok("Account status updated",
                authService.updateStatus(id, request.active(), http.getRemoteAddr())));
    }

    @PatchMapping("/users/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AuthUserView>> updateRole(@PathVariable Long id,
                                                                @RequestBody RoleUpdateRequest request,
                                                                HttpServletRequest http) {
        return ResponseEntity.ok(ApiResponse.ok("User role updated",
                authService.updateRole(id, request.role(), http.getRemoteAddr())));
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<AuthAuditLog>>> auditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return ResponseEntity.ok(ApiResponse.ok(authService.getAuditLogs(page, size)));
    }
}
