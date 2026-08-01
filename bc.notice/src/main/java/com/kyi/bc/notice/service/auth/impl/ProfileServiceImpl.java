package com.kyi.bc.notice.service.auth.impl;

import com.kyi.bc.notice.dto.auth.ProfileResponse;
import com.kyi.bc.notice.dto.auth.UpdateProfileRequest;
import com.kyi.bc.notice.exception.BusinessException;
import com.kyi.bc.notice.mapper.auth.UserMapper;
import com.kyi.bc.notice.model.auth.User;
import com.kyi.bc.notice.service.auth.ProfileService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {
    private final UserMapper userMapper;

    @Override
    public ProfileResponse getProfile(Long userId) {
        return toResponse(requireUser(userId));
    }

    @Override
    @Transactional
    public ProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = requireUser(userId);
        String email = request.email().trim().toLowerCase();
        User existing = userMapper.findByEmail(email);
        if (existing != null && !existing.getId().equals(userId)) {
            throw new BusinessException(HttpStatus.CONFLICT, "EMAIL_ALREADY_USED",
                    "Email sudah digunakan user lain");
        }
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateProfile(user);
        return toResponse(user);
    }

    private User requireUser(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User tidak ditemukan");
        }
        return user;
    }

    private ProfileResponse toResponse(User user) {
        return ProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .active(user.getActive())
                .emailVerified(user.getEmailVerified())
                .emailVerifiedAt(user.getEmailVerifiedAt())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
