package com.kyi.bc.notice.service.auth.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.kyi.bc.notice.service.auth.SessionService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class PasswordManagementServiceImplTest {
    @Mock private UserMapper userMapper;
    @Mock private PasswordResetTokenMapper tokenMapper;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private SessionService sessionService;
    private PasswordManagementServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PasswordManagementServiceImpl(userMapper, tokenMapper, passwordEncoder,
                sessionService, new AuthSecurityProperties());
    }

    @Test
    void changePasswordUpdatesHashAndInvalidatesSessions() {
        User user = user();
        when(userMapper.findById(7L)).thenReturn(user);
        when(passwordEncoder.matches("old-password", "hash")).thenReturn(true);
        when(passwordEncoder.matches("new-password", "hash")).thenReturn(false);
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");

        service.changePassword(7L, new ChangePasswordRequest("old-password", "new-password"));

        assertThat(user.getPasswordHash()).isEqualTo("new-hash");
        verify(userMapper).updatePassword(user);
        verify(sessionService).invalidateAllUserSessions(7L);
    }

    @Test
    void changePasswordRejectsInvalidCurrentPassword() {
        when(userMapper.findById(7L)).thenReturn(user());
        when(passwordEncoder.matches("wrong-password", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.changePassword(7L,
                new ChangePasswordRequest("wrong-password", "new-password")))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("CURRENT_PASSWORD_INVALID");
        verify(userMapper, never()).updatePassword(any());
    }

    @Test
    void forgotPasswordCreatesExposedDevelopmentToken() {
        User user = user();
        when(userMapper.findByEmail("user@example.com")).thenReturn(user);

        ForgotPasswordResponse response = service.createResetToken(
                new ForgotPasswordRequest("USER@EXAMPLE.COM"));

        assertThat(response.resetToken()).isNotBlank();
        assertThat(response.expiresAt()).isAfter(LocalDateTime.now());
        verify(tokenMapper).insert(any(PasswordResetToken.class));
    }

    @Test
    void resetPasswordConsumesTokenAndUnlocksAccount() {
        User user = user();
        user.setLockedUntil(LocalDateTime.now().plusMinutes(5));
        PasswordResetToken token = new PasswordResetToken();
        token.setId(11L);
        token.setUserId(7L);
        token.setUsed(0);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        when(tokenMapper.findByToken("reset-token")).thenReturn(token);
        when(userMapper.findById(7L)).thenReturn(user);
        when(passwordEncoder.matches("new-password", "hash")).thenReturn(false);
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");

        service.resetPassword(new ResetPasswordRequest("reset-token", "new-password"));

        assertThat(user.getLockedUntil()).isNull();
        verify(tokenMapper).markAsUsed(11L);
        verify(sessionService).invalidateAllUserSessions(7L);
    }

    private User user() {
        User user = new User();
        user.setId(7L);
        user.setEmail("user@example.com");
        user.setPasswordHash("hash");
        user.setActive(true);
        user.setFailedLoginAttempts(0);
        return user;
    }
}
