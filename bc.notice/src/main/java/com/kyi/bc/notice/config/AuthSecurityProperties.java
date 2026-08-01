package com.kyi.bc.notice.config;

import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@ConfigurationProperties(prefix = "app.auth")
public class AuthSecurityProperties {
    private final Login login = new Login();
    private final Password password = new Password();
    private final ForgotPassword forgotPassword = new ForgotPassword();

    @Data
    public static class Login {
        @Min(1)
        private int maxFailedAttempts = 5;
        @Min(1)
        private int lockMinutes = 15;
    }

    @Data
    public static class Password {
        @Min(8)
        private int minLength = 8;
    }

    @Data
    public static class ForgotPassword {
        @Min(1)
        private int maxRequests = 3;
        @Min(1)
        private int windowMinutes = 15;
        @Min(1)
        private int tokenMinutes = 30;
        private boolean exposeToken = true;
    }
}
