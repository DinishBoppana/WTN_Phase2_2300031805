package com.upms.auth.service;

import com.upms.auth.dto.AuthDtos.*;
import com.upms.auth.entity.AuthAuditLog;
import com.upms.auth.entity.AuthUser;
import com.upms.auth.entity.RefreshToken;
import com.upms.auth.repository.AuthAuditLogRepository;
import com.upms.auth.repository.AuthUserRepository;
import com.upms.auth.repository.RefreshTokenRepository;
import com.upms.common.api.PageResponse;
import com.upms.common.enums.Role;
import com.upms.common.event.KafkaTopics;
import com.upms.common.exception.*;
import com.upms.common.security.JwtService;
import com.upms.common.security.SecurityUtils;
import com.upms.common.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
    private final AuthUserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthAuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthEventPublisher eventPublisher;

    public AuthService(AuthUserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       AuthAuditLogRepository auditLogRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public AuthTokenResponse register(RegisterRequest req, String ipAddress) {
        String normalizedEmail = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }

        Role requestedRole = req.role() == null ? Role.STUDENT : req.role();
        UserPrincipal current = SecurityUtils.getCurrentUserOrNull();
        if ((requestedRole == Role.ADMIN || requestedRole == Role.PLACEMENT_OFFICER)
                && (current == null || current.getRole() != Role.ADMIN)) {
            throw new ForbiddenException("Only an ADMIN can register ADMIN or PLACEMENT_OFFICER accounts");
        }

        AuthUser user = new AuthUser();
        user.setFullName(req.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(requestedRole);
        user.setActive(true);
        user.setLastLoginAt(Instant.now());
        user = userRepository.save(user);

        auditLogRepository.save(AuthAuditLog.of(user.getEmail(), "REGISTER",
                "Registered account with role " + user.getRole(), ipAddress));

        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", user.getId());
        payload.put("email", user.getEmail());
        payload.put("fullName", user.getFullName());
        payload.put("role", user.getRole().name());
        payload.put("department", req.department() != null ? req.department() : "CSE");
        payload.put("phone", req.phone() != null ? req.phone() : "");
        eventPublisher.publish(KafkaTopics.USER_REGISTERED, String.valueOf(user.getId()), "USER_REGISTERED", payload);

        return issueTokens(user);
    }

    @Transactional
    public AuthTokenResponse login(LoginRequest req, String ipAddress) {
        AuthUser user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.isActive()) {
            auditLogRepository.save(AuthAuditLog.of(user.getEmail(), "LOGIN_BLOCKED",
                    "Login attempted on deactivated account", ipAddress));
            throw new ForbiddenException("Your account has been deactivated. Contact the administrator.");
        }

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            auditLogRepository.save(AuthAuditLog.of(user.getEmail(), "LOGIN_FAILED",
                    "Invalid password attempt", ipAddress));
            throw new UnauthorizedException("Invalid email or password");
        }

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        auditLogRepository.save(AuthAuditLog.of(user.getEmail(), "LOGIN", "Successful login", ipAddress));
        return issueTokens(user);
    }

    @Transactional
    public AuthTokenResponse refresh(RefreshRequest req) {
        RefreshToken stored = refreshTokenRepository.findByToken(req.refreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now()) || !jwtService.isValid(req.refreshToken())) {
            throw new UnauthorizedException("Refresh token has expired or been revoked");
        }

        AuthUser user = userRepository.findById(stored.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User not found for refresh token"));

        if (!user.isActive()) {
            throw new ForbiddenException("Account is deactivated");
        }

        stored.setRevoked(true);
        refreshTokenRepository.save(stored);
        return issueTokens(user);
    }

    @Transactional
    public void logout(String refreshToken, String ipAddress) {
        UserPrincipal current = SecurityUtils.getCurrentUserOrNull();
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenRepository.findByToken(refreshToken).ifPresent(rt -> {
                rt.setRevoked(true);
                refreshTokenRepository.save(rt);
            });
        } else if (current != null) {
            refreshTokenRepository.findByUserIdAndRevokedFalse(current.getUserId())
                    .forEach(rt -> {
                        rt.setRevoked(true);
                        refreshTokenRepository.save(rt);
                    });
        }
        if (current != null) {
            auditLogRepository.save(AuthAuditLog.of(current.getEmail(), "LOGOUT", "User logged out", ipAddress));
        }
    }

    @Transactional
    public void changePassword(ChangePasswordRequest req, String ipAddress) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        AuthUser user = userRepository.findById(current.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(req.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);

        refreshTokenRepository.findByUserIdAndRevokedFalse(user.getId())
                .forEach(rt -> {
                    rt.setRevoked(true);
                    refreshTokenRepository.save(rt);
                });

        auditLogRepository.save(AuthAuditLog.of(user.getEmail(), "PASSWORD_CHANGED", "Password updated", ipAddress));
    }

    @Transactional(readOnly = true)
    public AuthUserView getCurrentProfile() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        AuthUser user = userRepository.findById(current.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toView(user);
    }

    @Transactional(readOnly = true)
    public PageResponse<AuthUserView> listUsers(int page, int size) {
        Page<AuthUser> result = userRepository.findAll(PageRequest.of(page, size));
        return new PageResponse<>(
                result.getContent().stream().map(this::toView).toList(),
                result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.isLast()
        );
    }

    @Transactional
    public AuthUserView updateStatus(Long userId, boolean active, String ipAddress) {
        AuthUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.setActive(active);
        user = userRepository.save(user);
        if (!active) {
            refreshTokenRepository.findByUserIdAndRevokedFalse(user.getId())
                    .forEach(rt -> {
                        rt.setRevoked(true);
                        refreshTokenRepository.save(rt);
                    });
        }
        UserPrincipal actor = SecurityUtils.getCurrentUser();
        auditLogRepository.save(AuthAuditLog.of(actor.getEmail(), active ? "ACCOUNT_ACTIVATED" : "ACCOUNT_DEACTIVATED",
                "Target user: " + user.getEmail(), ipAddress));
        return toView(user);
    }

    @Transactional
    public AuthUserView updateRole(Long userId, Role role, String ipAddress) {
        if (role == null) throw new BadRequestException("Role is required");
        AuthUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.setRole(role);
        user = userRepository.save(user);
        UserPrincipal actor = SecurityUtils.getCurrentUser();
        auditLogRepository.save(AuthAuditLog.of(actor.getEmail(), "ROLE_UPDATED",
                "Updated " + user.getEmail() + " role to " + role, ipAddress));
        return toView(user);
    }

    @Transactional(readOnly = true)
    public PageResponse<AuthAuditLog> getAuditLogs(int page, int size) {
        Page<AuthAuditLog> logs = auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
        return new PageResponse<>(logs.getContent(), logs.getNumber(), logs.getSize(),
                logs.getTotalElements(), logs.getTotalPages(), logs.isLast());
    }

    private AuthTokenResponse issueTokens(AuthUser user) {
        String access = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getFullName(), user.getRole());
        String refresh = jwtService.generateRefreshToken(user.getId(), user.getEmail());

        RefreshToken rt = new RefreshToken();
        rt.setUserId(user.getId());
        rt.setToken(refresh);
        rt.setExpiresAt(Instant.now().plusMillis(jwtService.getRefreshExpirationMs()));
        rt.setRevoked(false);
        refreshTokenRepository.save(rt);

        return new AuthTokenResponse(access, refresh, "Bearer", jwtService.getAccessExpirationMs(), toView(user));
    }

    private AuthUserView toView(AuthUser user) {
        return new AuthUserView(user.getId(), user.getEmail(), user.getFullName(),
                user.getRole(), user.isActive(), user.getLastLoginAt(), user.getCreatedAt());
    }
}
