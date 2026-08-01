package com.kyi.bc.notice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ceisa")
public class CeisaProperties {
    private String baseUrl = "https://apis-gw.beacukai.go.id/v2/openapi";
    private String apiKey;
    private String clientId;
    private String clientSecret;
    private String username;
    private String password;
    private int connectTimeout = 30_000;
    private int readTimeout = 60_000;
    private boolean forwardToCeisa = true;

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    public String getClientSecret() { return clientSecret; }
    public void setClientSecret(String clientSecret) { this.clientSecret = clientSecret; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public int getConnectTimeout() { return connectTimeout; }
    public void setConnectTimeout(int connectTimeout) { this.connectTimeout = connectTimeout; }
    public int getReadTimeout() { return readTimeout; }
    public void setReadTimeout(int readTimeout) { this.readTimeout = readTimeout; }
    public boolean isForwardToCeisa() { return forwardToCeisa; }
    public void setForwardToCeisa(boolean forwardToCeisa) { this.forwardToCeisa = forwardToCeisa; }
}
