package com.kyi.bc.notice.service;

import com.kyi.bc.notice.config.CeisaProperties;
import com.kyi.bc.notice.dto.CeisaTokenResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

@Service
@ConditionalOnProperty(prefix = "ceisa", name = "client-id")
public class CeisaTokenService {
    private final CeisaProperties props;
    private final WebClient webClient;
    private final AtomicReference<Token> cached = new AtomicReference<>();
    private final Object lock = new Object();

    public CeisaTokenService(CeisaProperties props, WebClient.Builder builder) {
        this.props = props;
        this.webClient = builder.baseUrl(props.getBaseUrl()).build();
    }

    public String getAccessToken() {
        Token current = cached.get();
        if (current != null && current.expiresAt > Instant.now().toEpochMilli() + 30_000) {
            return current.accessToken;
        }
        synchronized (lock) {
            current = cached.get();
            if (current != null && current.expiresAt > Instant.now().toEpochMilli() + 30_000) {
                return current.accessToken;
            }
            Token fresh = fetchToken();
            cached.set(fresh);
            return fresh.accessToken;
        }
    }

    public void invalidate() { cached.set(null); }

    private Token fetchToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", orEmpty(props.getClientId()));
        form.add("client_secret", orEmpty(props.getClientSecret()));
        form.add("username", orEmpty(props.getUsername()));
        form.add("password", orEmpty(props.getPassword()));
        try {
            CeisaTokenResponse res = webClient.post()
                    .uri("/invoke/pub.apigateway.oauth2/getAccessToken")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(form))
                    .retrieve()
                    .bodyToMono(CeisaTokenResponse.class)
                    .block();
            if (res == null || res.getAccessToken() == null) {
                throw new IllegalStateException("CEISA token response invalid");
            }
            long ttl = res.getExpiresIn() > 0 ? res.getExpiresIn() : 3600;
            return new Token(res.getAccessToken(), Instant.now().toEpochMilli() + ttl * 1000L);
        } catch (WebClientResponseException e) {
            throw new IllegalStateException("CEISA auth failed: " + e.getStatusCode() + " " + e.getResponseBodyAsString(), e);
        }
    }

    private static String orEmpty(String s) { return s == null ? "" : s; }

    private record Token(String accessToken, long expiresAt) {}
}
