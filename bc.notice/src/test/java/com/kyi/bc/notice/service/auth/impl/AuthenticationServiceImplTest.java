package com.kyi.bc.notice.service.auth.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kyi.bc.notice.config.AuthSecurityProperties;
import com.kyi.bc.notice.dto.auth.LoginRequest;
import com.kyi.bc.notice.dto.auth.LoginResponse;
import com.kyi.bc.notice.exception.BusinessException;
import com.kyi.bc.notice.mapper.auth.UserMapper;
import com.kyi.bc.notice.model.auth.User;
import com.kyi.bc.notice.service.auth.SessionService;
import com.kyi.bc.notice.utils.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private SessionService sessionService;

    private AuthenticationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AuthenticationServiceImpl(userMapper, passwordEncoder, jwtTokenProvider,
                sessionService, new AuthSecurityProperties());
        ReflectionTestUtils.setField(service, "emailVerificationEnabled", false);
    }

    @Test
    void loginCreatesTokensAndReturnsEmptyAuthorizationCollections() {
        LoginRequest request = request();
        User user = user();
        when(userMapper.findByUsernameOrEmail("user@example.com")).thenReturn(user);
        when(passwordEncoder.matches("secret", "hash")).thenReturn(true);
        when(jwtTokenProvider.generateAccessToken(7L, "user")).thenReturn("access");
        when(jwtTokenProvider.generateRefreshToken(7L)).thenReturn("refresh");

        LoginResponse response = service.login(request);

        assertThat(response.getAccessToken()).isEqualTo("access");
        assertThat(response.getRefreshToken()).isEqualTo("refresh");
        assertThat(response.getRoles()).isEmpty();
        assertThat(response.getMenus()).isEmpty();
        assertThat(response.getPermissions()).isEmpty();
        verify(sessionService).saveSession(7L, "access", "refresh");
    }

    @Test
    void invalidPasswordRegistersFailedAttempt() {
        User user = user();
        when(userMapper.findByUsernameOrEmail("user@example.com")).thenReturn(user);
        when(passwordEncoder.matches("secret", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.login(request()))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("INVALID_CREDENTIALS");

        assertThat(user.getFailedLoginAttempts()).isEqualTo(1);
        verify(userMapper).updateLoginSecurity(user);
        verify(sessionService, never()).saveSession(any(), any(), any());
    }

    @Test
    void refreshRejectsAccessToken() {
        when(jwtTokenProvider.validateToken("access")).thenReturn(true);
        when(jwtTokenProvider.isRefreshToken("access")).thenReturn(false);

        assertThatThrownBy(() -> service.refresh("access"))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("SESSION_EXPIRED");
    }

    private LoginRequest request() {
        LoginRequest request = new LoginRequest();
        request.setUsernameOrEmail(" USER@EXAMPLE.COM ");
        request.setPassword("secret");
        return request;
    }

    private User user() {
        User user = new User();
        user.setId(7L);
        user.setUsername("user");
        user.setEmail("user@example.com");
        user.setPasswordHash("hash");
        user.setActive(true);
        user.setEmailVerified(false);
        user.setFailedLoginAttempts(0);
        return user;
    }
}
