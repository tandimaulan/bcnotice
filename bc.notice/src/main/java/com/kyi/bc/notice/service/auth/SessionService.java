package com.kyi.bc.notice.service.auth;

public interface SessionService {
    void saveSession(Long userId, String accessToken, String refreshToken);
    Long getUserId(String token);
    Long getUserIdByRefreshToken(String refreshToken);
    void invalidate(String token);
    void invalidateAllUserSessions(Long userId);
    boolean isValid(String token);
    void touch(String token);
    void cleanExpiredSessions();
}
