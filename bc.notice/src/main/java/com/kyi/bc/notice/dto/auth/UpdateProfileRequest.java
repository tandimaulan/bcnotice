package com.kyi.bc.notice.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Nama lengkap wajib diisi")
        @Size(max = 255, message = "Nama lengkap maksimal 255 karakter") String fullName,
        @NotBlank(message = "Email wajib diisi")
        @Email(message = "Format email tidak valid")
        @Size(max = 255, message = "Email maksimal 255 karakter") String email) {
}
