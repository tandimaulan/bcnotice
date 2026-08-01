package com.kyi.bc.notice.service.auth;

import com.kyi.bc.notice.dto.auth.ChangePasswordRequest;
import com.kyi.bc.notice.dto.auth.ForgotPasswordRequest;
import com.kyi.bc.notice.dto.auth.ForgotPasswordResponse;
import com.kyi.bc.notice.dto.auth.ResetPasswordRequest;

public interface PasswordManagementService {
    void changePassword(Long userId, ChangePasswordRequest request);
    ForgotPasswordResponse createResetToken(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
}
