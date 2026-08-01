package com.kyi.bc.notice.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
    public static final String AUTH_ERROR_CODE_ATTRIBUTE = "auth.error.code";
    public static final String AUTH_ERROR_MESSAGE_ATTRIBUTE = "auth.error.message";
    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        String code = (String) request.getAttribute(AUTH_ERROR_CODE_ATTRIBUTE);
        String message = (String) request.getAttribute(AUTH_ERROR_MESSAGE_ATTRIBUTE);
        log.debug("Authentication entry point invoked: code={} message={} exception={}",
                code, message, authException == null ? "null" : authException.getClass().getSimpleName());
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), Map.of(
                "code", code == null ? "UNAUTHORIZED" : code,
                "message", message == null ? "Akses tidak diizinkan" : message));
    }

    @org.springframework.stereotype.Component
    public static class DebugAccessDeniedHandler implements AccessDeniedHandler {
        @Override
        public void handle(HttpServletRequest request, HttpServletResponse response,
                           AccessDeniedException exception) throws IOException {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"code\":\"ACCESS_DENIED\",\"message\":\"Akses tidak diizinkan\"}");
        }
    }
}
