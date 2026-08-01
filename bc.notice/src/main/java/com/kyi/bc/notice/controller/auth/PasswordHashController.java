package com.kyi.bc.notice.controller.auth;

import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/hash")
@Profile({"local", "dev"})
public class PasswordHashController {
    private final PasswordEncoder passwordEncoder;

    public PasswordHashController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public Map<String, String> hash(@RequestParam String password) {
        return Map.of("password", password, "hash", passwordEncoder.encode(password));
    }
}
