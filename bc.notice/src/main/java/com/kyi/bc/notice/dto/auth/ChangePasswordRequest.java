package com.kyi.bc.notice.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @NotBlank(message = "Password lama wajib diisi") String currentPassword,
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @NotBlank(message = "Password baru wajib diisi")
        @Size(min = 8, max = 100, message = "Password baru harus 8-100 karakter") String newPassword) {
}
