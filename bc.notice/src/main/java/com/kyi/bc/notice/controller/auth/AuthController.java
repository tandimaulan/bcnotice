package com.kyi.bc.notice.controller.auth;

import com.kyi.bc.notice.dto.auth.LoginRequest;
import com.kyi.bc.notice.dto.auth.LoginResponse;
import com.kyi.bc.notice.dto.auth.RefreshTokenRequest;
import com.kyi.bc.notice.dto.auth.ChangePasswordRequest;
import com.kyi.bc.notice.dto.auth.ForgotPasswordRequest;
import com.kyi.bc.notice.dto.auth.ForgotPasswordResponse;
import com.kyi.bc.notice.dto.auth.ResetPasswordRequest;
import com.kyi.bc.notice.exception.BusinessException;
import com.kyi.bc.notice.service.auth.AuthenticationService;
import com.kyi.bc.notice.service.auth.PasswordManagementService;
import com.kyi.bc.notice.service.auth.impl.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationService authenticationService;
    private final PasswordManagementService passwordManagementService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authenticationService.login(request);
    }

    @PostMapping("/refresh")
    public LoginResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authenticationService.refresh(request.refreshToken());
    }

    @PostMapping("/forgot-password")
    public ForgotPasswordResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return passwordManagementService.createResetToken(request);
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordManagementService.resetPassword(request);
    }

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal UserPrincipal principal,
                               @Valid @RequestBody ChangePasswordRequest request) {
        passwordManagementService.changePassword(principal.getUser().getId(), request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Akses tidak diizinkan");
        }
        authenticationService.logout(authorization.substring(7));
    }
}
