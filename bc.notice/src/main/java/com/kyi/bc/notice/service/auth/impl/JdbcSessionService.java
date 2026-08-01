package com.kyi.bc.notice.service.auth.impl;

import com.kyi.bc.notice.mapper.auth.SessionMapper;
import com.kyi.bc.notice.model.auth.Session;
import com.kyi.bc.notice.service.auth.SessionService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class JdbcSessionService implements SessionService {
    private final SessionMapper sessionMapper;

    @Value("${app.session.idle-timeout-minutes:30}")
    private int idleTimeoutMinutes;

    @Override
    @Transactional
    public void saveSession(Long userId, String accessToken, String refreshToken) {
        sessionMapper.deleteByUserId(userId);
        LocalDateTime now = LocalDateTime.now();
        sessionMapper.insert(Session.builder()
                .token(accessToken)
                .userId(userId)
                .refreshToken(refreshToken)
                .createdAt(now)
                .expiresAt(now.plusMinutes(idleTimeoutMinutes))
                .build());
    }

    @Override
    public Long getUserId(String token) {
        return getValidUserId(sessionMapper.findByToken(token));
    }

    @Override
    public Long getUserIdByRefreshToken(String refreshToken) {
        return getValidUserId(sessionMapper.findByRefreshToken(refreshToken));
    }

    @Override
    @Transactional
    public void invalidate(String token) {
        sessionMapper.deleteByToken(token);
    }

    @Override
    @Transactional
    public void invalidateAllUserSessions(Long userId) {
        sessionMapper.deleteByUserId(userId);
    }

    @Override
    public boolean isValid(String token) {
        Session session = sessionMapper.findByToken(token);
        return session != null && session.getExpiresAt() != null
                && session.getExpiresAt().isAfter(LocalDateTime.now());
    }

    @Override
    @Transactional
    public void touch(String token) {
        Session session = sessionMapper.findByToken(token);
        if (session == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        if (session.getExpiresAt() == null || !session.getExpiresAt().isAfter(now)) {
            sessionMapper.deleteByToken(token);
            return;
        }
        sessionMapper.updateExpiresAtByToken(token, now.plusMinutes(idleTimeoutMinutes));
    }

    @Override
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cleanExpiredSessions() {
        int deleted = sessionMapper.deleteExpired(LocalDateTime.now());
        if (deleted > 0) {
            log.info("Cleaned up {} expired sessions", deleted);
        }
    }

    private Long getValidUserId(Session session) {
        if (session == null) {
            return null;
        }
        LocalDateTime expiresAt = session.getExpiresAt();
        if (expiresAt == null || !expiresAt.isAfter(LocalDateTime.now())) {
            sessionMapper.deleteByToken(session.getToken());
            return null;
        }
        return session.getUserId();
    }
}
