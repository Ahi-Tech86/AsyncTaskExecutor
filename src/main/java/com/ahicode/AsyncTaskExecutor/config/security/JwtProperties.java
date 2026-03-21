package com.ahicode.AsyncTaskExecutor.config.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Component
@ConfigurationProperties(prefix = "application.security.jwt")
public class JwtProperties {

    private final RefreshTokenProperties refreshToken = new RefreshTokenProperties();
    private final AccessTokenProperties accessToken = new AccessTokenProperties();

    @Setter
    @Getter
    public static class AccessTokenProperties {
        private String secretKey;
        private Long expiration;
    }

    @Setter
    @Getter
    public static class RefreshTokenProperties {
        private String secretKey;
        private Long expiration;
    }
}
