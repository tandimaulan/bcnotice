package com.kyi.bc.notice.service.auth;

import com.kyi.bc.notice.dto.auth.LoginRequest;
import com.kyi.bc.notice.dto.auth.LoginResponse;

public interface AuthenticationService {
    LoginResponse login(LoginRequest request);
    LoginResponse refresh(String refreshToken);
    void logout(String token);
    Long getUserIdByToken(String token);
}
