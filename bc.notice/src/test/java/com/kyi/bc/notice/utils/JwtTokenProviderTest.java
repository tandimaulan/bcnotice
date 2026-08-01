package com.kyi.bc.notice.utils;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtTokenProviderTest {
    private JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        provider = new JwtTokenProvider();
        ReflectionTestUtils.setField(provider, "secret", "01234567890123456789012345678901");
        ReflectionTestUtils.setField(provider, "accessTokenExpirationMs", 60_000L);
        ReflectionTestUtils.setField(provider, "refreshTokenExpirationMs", 120_000L);
        provider.init();
    }

    @Test
    void generatesAccessTokenWithoutAuthoritiesClaim() {
        String token = provider.generateAccessToken(7L, "user");

        assertThat(provider.validateToken(token)).isTrue();
        assertThat(provider.getUserId(token)).isEqualTo(7L);
        assertThat(provider.isRefreshToken(token)).isFalse();
        assertThat(provider.parseClaims(token)).containsEntry("username", "user");
        assertThat(provider.parseClaims(token)).doesNotContainKey("authorities");
    }

    @Test
    void marksRefreshTokenWithTypeClaim() {
        String token = provider.generateRefreshToken(7L);

        assertThat(provider.validateToken(token)).isTrue();
        assertThat(provider.isRefreshToken(token)).isTrue();
    }
}
