package com.kyi.bc.notice.service.auth.impl;

import com.kyi.bc.notice.config.AuthSecurityProperties;
import com.kyi.bc.notice.dto.auth.ChangePasswordRequest;
import com.kyi.bc.notice.dto.auth.ForgotPasswordRequest;
import com.kyi.bc.notice.dto.auth.ForgotPasswordResponse;
import com.kyi.bc.notice.dto.auth.ResetPasswordRequest;
import com.kyi.bc.notice.exception.BusinessException;
import com.kyi.bc.notice.mapper.auth.PasswordResetTokenMapper;
import com.kyi.bc.notice.mapper.auth.UserMapper;
import com.kyi.bc.notice.model.auth.PasswordResetToken;
import com.kyi.bc.notice.model.auth.User;
import com.kyi.bc.notice.service.auth.PasswordManagementService;
import com.kyi.bc.notice.service.auth.SessionService;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PasswordManagementServiceImpl implements PasswordManagementService {
    private final UserMapper userMapper;
    private final PasswordResetTokenMapper resetTokenMapper;
    private final PasswordEncoder passwordEncoder;
    private final SessionService sessionService;
    private final AuthSecurityProperties properties;

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = requireUser(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "CURRENT_PASSWORD_INVALID",
                    "Password lama tidak sesuai");
        }
        updatePassword(user, request.newPassword());
    }

    @Override
    @Transactional
    public ForgotPasswordResponse createResetToken(ForgotPasswordRequest request) {
        User user = userMapper.findByEmail(request.email().trim().toLowerCase());
        String genericMessage = "Jika email terdaftar, token reset password akan dibuat";
        if (user == null || !Boolean.TRUE.equals(user.getActive())) {
            return new ForgotPasswordResponse(genericMessage, null, null);
        }
        AuthSecurityProperties.ForgotPassword config = properties.getForgotPassword();
        LocalDateTime now = LocalDateTime.now();
        int count = resetTokenMapper.countCreatedSince(user.getId(),
                now.minusMinutes(config.getWindowMinutes()));
        if (count >= config.getMaxRequests()) {
            throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS, "RESET_RATE_LIMITED",
                    "Terlalu banyak permintaan reset password. Coba lagi nanti");
        }
        resetTokenMapper.markUnusedAsUsedByUserId(user.getId());
        PasswordResetToken token = new PasswordResetToken();
        token.setUserId(user.getId());
        token.setToken(UUID.randomUUID().toString());
        token.setCreatedAt(now);
        token.setExpiresAt(now.plusMinutes(config.getTokenMinutes()));
        token.setUsed(0);
        resetTokenMapper.insert(token);
        return config.isExposeToken()
                ? new ForgotPasswordResponse("Token reset password berhasil dibuat",
                        token.getToken(), token.getExpiresAt())
                : new ForgotPasswordResponse(genericMessage, null, null);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken token = resetTokenMapper.findByToken(request.token().trim());
        if (token == null) {
            throw resetError("RESET_TOKEN_INVALID", "Token reset password tidak valid");
        }
        if (Integer.valueOf(1).equals(token.getUsed())) {
            throw resetError("RESET_TOKEN_USED", "Token reset password sudah digunakan");
        }
        if (token.getExpiresAt() == null || !token.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw resetError("RESET_TOKEN_EXPIRED", "Token reset password sudah kedaluwarsa");
        }
        User user = requireUser(token.getUserId());
        updatePassword(user, request.newPassword());
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateLoginSecurity(user);
        resetTokenMapper.markAsUsed(token.getId());
    }

    private void updatePassword(User user, String newPassword) {
        if (newPassword.length() < properties.getPassword().getMinLength()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "PASSWORD_TOO_SHORT",
                    "Password baru minimal " + properties.getPassword().getMinLength() + " karakter");
        }
        if (passwordEncoder.matches(newPassword, user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "PASSWORD_REUSED",
                    "Password baru tidak boleh sama dengan password saat ini");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updatePassword(user);
        sessionService.invalidateAllUserSessions(user.getId());
    }

    private User requireUser(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User tidak ditemukan");
        }
        return user;
    }

    private BusinessException resetError(String code, String message) {
        return new BusinessException(HttpStatus.BAD_REQUEST, code, message);
    }
}
