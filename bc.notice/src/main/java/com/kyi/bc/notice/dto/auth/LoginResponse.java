package com.kyi.bc.notice.dto.auth;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LoginResponse {
    Long userId;
    String username;
    String fullName;
    String email;
    String authToken;
    String accessToken;
    String refreshToken;
    @Builder.Default
    List<String> roles = List.of();
    @Builder.Default
    List<Object> menus = List.of();
    @Builder.Default
    List<String> permissions = List.of();
    Boolean otpRequired;
    String message;
}
