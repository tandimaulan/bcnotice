package com.kyi.bc.notice.filter;

import com.kyi.bc.notice.config.RestAuthenticationEntryPoint;
import com.kyi.bc.notice.service.auth.SessionService;
import com.kyi.bc.notice.service.auth.impl.CustomUserDetailsService;
import com.kyi.bc.notice.utils.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService userDetailsService;
    private final SessionService sessionService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);
        if (StringUtils.hasText(token)) {
            if (jwtTokenProvider.isTokenExpired(token)) {
                markUnauthorized(request, "ACCESS_TOKEN_EXPIRED", "Access token telah berakhir");
            } else if (!jwtTokenProvider.validateToken(token) || jwtTokenProvider.isRefreshToken(token)) {
                markUnauthorized(request, "INVALID_TOKEN", "Token tidak valid");
            } else {
                authenticate(request, token);
            }
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(HttpServletRequest request, String token) {
        Long userId = sessionService.getUserId(token);
        if (userId == null) {
            markUnauthorized(request, "SESSION_EXPIRED", "Session Anda telah berakhir");
            return;
        }
        try {
            UserDetails details = userDetailsService.loadUserByUserId(userId);
            if (!details.isEnabled() || !details.isAccountNonLocked()) {
                markUnauthorized(request, "INVALID_USER", "User tidak valid atau tidak aktif");
                return;
            }
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities()));
            sessionService.touch(token);
        } catch (UsernameNotFoundException exception) {
            markUnauthorized(request, "INVALID_USER", "User tidak valid atau tidak aktif");
        }
    }

    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        return StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")
                ? bearerToken.substring(7) : null;
    }

    private void markUnauthorized(HttpServletRequest request, String code, String message) {
        request.setAttribute(RestAuthenticationEntryPoint.AUTH_ERROR_CODE_ATTRIBUTE, code);
        request.setAttribute(RestAuthenticationEntryPoint.AUTH_ERROR_MESSAGE_ATTRIBUTE, message);
        SecurityContextHolder.clearContext();
    }
}
