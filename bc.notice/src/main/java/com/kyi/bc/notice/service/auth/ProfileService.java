package com.kyi.bc.notice.service.auth;

import com.kyi.bc.notice.dto.auth.ProfileResponse;
import com.kyi.bc.notice.dto.auth.UpdateProfileRequest;

public interface ProfileService {
    ProfileResponse getProfile(Long userId);
    ProfileResponse updateProfile(Long userId, UpdateProfileRequest request);
}
