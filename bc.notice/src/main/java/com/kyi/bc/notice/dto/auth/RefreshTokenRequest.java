package com.kyi.bc.notice.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
        @NotBlank(message = "Refresh token wajib diisi") String refreshToken) {
}
