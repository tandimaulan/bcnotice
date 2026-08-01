package com.kyi.bc.notice.service.auth.impl;

import com.kyi.bc.notice.config.AuthSecurityProperties;
import com.kyi.bc.notice.dto.auth.LoginRequest;
import com.kyi.bc.notice.dto.auth.LoginResponse;
import com.kyi.bc.notice.exception.BusinessException;
import com.kyi.bc.notice.mapper.auth.UserMapper;
import com.kyi.bc.notice.model.auth.User;
import com.kyi.bc.notice.service.auth.AuthenticationService;
import com.kyi.bc.notice.service.auth.SessionService;
import com.kyi.bc.notice.utils.JwtTokenProvider;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private static final String SESSION_EXPIRED_CODE = "SESSION_EXPIRED";
    private static final String SESSION_EXPIRED_MESSAGE = "Session Anda telah berakhir";

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final SessionService sessionService;
    private final AuthSecurityProperties authSecurityProperties;

    @Value("${app.auth.email-verification.enabled:false}")
    private boolean emailVerificationEnabled;

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = authenticate(request);
        resetLoginSecurity(user);
        return buildSuccessResponse(user, "Login berhasil");
    }

    @Override
    @Transactional
    public LoginResponse refresh(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken) || !jwtTokenProvider.isRefreshToken(refreshToken)) {
            throw sessionExpired();
        }
        Long activeUserId = sessionService.getUserIdByRefreshToken(refreshToken);
        if (activeUserId == null || !activeUserId.equals(jwtTokenProvider.getUserId(refreshToken))) {
            throw sessionExpired();
        }
        User user = userMapper.findById(activeUserId);
        if (user == null || !Boolean.TRUE.equals(user.getActive())
                || (emailVerificationEnabled && !Boolean.TRUE.equals(user.getEmailVerified()))) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "INVALID_USER", "User tidak valid atau tidak aktif");
        }
        return buildSuccessResponse(user, null);
    }

    @Override
    public void logout(String token) {
        sessionService.invalidate(token);
    }

    @Override
    public Long getUserIdByToken(String token) {
        return sessionService.getUserId(token);
    }

    private User authenticate(LoginRequest request) {
        String identifier = normalizeIdentifier(request.getUsernameOrEmail());
        User user = userMapper.findByUsernameOrEmail(identifier);
        if (user == null) {
            throw invalidCredentials();
        }
        LocalDateTime now = LocalDateTime.now();
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(now)) {
            throw new BusinessException(HttpStatus.LOCKED, "ACCOUNT_LOCKED",
                    "Akun terkunci sampai " + user.getLockedUntil());
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            registerFailedLogin(user);
            throw invalidCredentials();
        }
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "INACTIVE_USER", "User tidak aktif");
        }
        if (emailVerificationEnabled && !Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "EMAIL_NOT_VERIFIED", "Email belum diverifikasi");
        }
        return user;
    }

    private LoginResponse buildSuccessResponse(User user, String message) {
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());
        sessionService.saveSession(user.getId(), accessToken, refreshToken);
        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .authToken(accessToken)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .otpRequired(Boolean.FALSE)
                .message(message)
                .build();
    }

    private void registerFailedLogin(User user) {
        int attempts = Optional.ofNullable(user.getFailedLoginAttempts()).orElse(0) + 1;
        user.setFailedLoginAttempts(attempts);
        if (attempts >= authSecurityProperties.getLogin().getMaxFailedAttempts()) {
            user.setLockedUntil(LocalDateTime.now().plusMinutes(authSecurityProperties.getLogin().getLockMinutes()));
            user.setFailedLoginAttempts(0);
        }
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateLoginSecurity(user);
    }

    private void resetLoginSecurity(User user) {
        if (Optional.ofNullable(user.getFailedLoginAttempts()).orElse(0) == 0 && user.getLockedUntil() == null) {
            return;
        }
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateLoginSecurity(user);
    }

    private String normalizeIdentifier(String identifier) {
        String normalized = identifier.trim();
        return normalized.contains("@") ? normalized.toLowerCase() : normalized;
    }

    private BusinessException invalidCredentials() {
        return new BusinessException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS",
                "Username/email atau password tidak valid");
    }

    private BusinessException sessionExpired() {
        return new BusinessException(HttpStatus.UNAUTHORIZED, SESSION_EXPIRED_CODE, SESSION_EXPIRED_MESSAGE);
    }
}
