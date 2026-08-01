package com.kyi.bc.notice.dto.auth;

import java.time.LocalDateTime;

public record ForgotPasswordResponse(String message, String resetToken, LocalDateTime expiresAt) {
}
