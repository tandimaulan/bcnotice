package com.kyi.bc.notice.dto.auth;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ProfileResponse {
    Long id;
    String username;
    String email;
    String fullName;
    Boolean active;
    Boolean emailVerified;
    LocalDateTime emailVerifiedAt;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
