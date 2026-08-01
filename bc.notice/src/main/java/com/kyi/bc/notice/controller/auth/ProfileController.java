package com.kyi.bc.notice.controller.auth;

import com.kyi.bc.notice.dto.auth.ProfileResponse;
import com.kyi.bc.notice.dto.auth.UpdateProfileRequest;
import com.kyi.bc.notice.service.auth.ProfileService;
import com.kyi.bc.notice.service.auth.impl.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;

    @GetMapping
    public ProfileResponse getProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return profileService.getProfile(principal.getUser().getId());
    }

    @PutMapping
    public ProfileResponse updateProfile(@AuthenticationPrincipal UserPrincipal principal,
                                         @Valid @RequestBody UpdateProfileRequest request) {
        return profileService.updateProfile(principal.getUser().getId(), request);
    }
}
