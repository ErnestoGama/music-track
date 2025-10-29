package com.musictrack.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "spotify.api")
@Data
public class SpotifyConfig {
    private String baseUrl;
    private String authUrl;
    private String clientId;
    private String clientSecret;
}