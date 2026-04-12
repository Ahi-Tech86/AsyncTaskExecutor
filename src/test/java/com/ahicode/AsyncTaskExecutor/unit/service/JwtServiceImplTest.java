package com.ahicode.AsyncTaskExecutor.unit.service;

import com.ahicode.AsyncTaskExecutor.config.security.JwtKeyProvider;
import com.ahicode.AsyncTaskExecutor.config.security.JwtProperties;
import com.ahicode.AsyncTaskExecutor.service.jwt.JwtServiceImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.security.Key;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JwtServiceImplTest {

    private JwtServiceImpl jwtService;

    @Mock
    private JwtKeyProvider keyProvider;
    @Mock
    private JwtProperties properties;

    private Key mockAccessKey;
    private Key mockRefreshKey;

    @BeforeEach
    void setup() {
        Long accessExpiration = 3600000L;
        Long refreshExpiration = 86400000L;

        mockAccessKey = Keys.hmacShaKeyFor("dGVzdEFjY2Vzc1NlY3JldEtleUZvckpXVFRlc3RpbmcxMjM0NTY3ODkw".getBytes());
        mockRefreshKey = Keys.hmacShaKeyFor("dGVzdFJlZnJlc2hTZWNyZXRLZXlGb3JKV1RUZXN0aW5nMTIzNDU2Nzg5MA==".getBytes());

        JwtProperties.AccessTokenProperties accessProp = mock(JwtProperties.AccessTokenProperties.class);
        JwtProperties.RefreshTokenProperties refreshProp = mock(JwtProperties.RefreshTokenProperties.class);

        when(properties.getAccessToken()).thenReturn(accessProp);
        when(properties.getRefreshToken()).thenReturn(refreshProp);
        when(accessProp.getSecretKey()).thenReturn("accessSecret");
        when(refreshProp.getSecretKey()).thenReturn("refreshSecret");
        when(accessProp.getExpiration()).thenReturn(accessExpiration);
        when(refreshProp.getExpiration()).thenReturn(refreshExpiration);

        when(keyProvider.getSignKey("accessSecret")).thenReturn(mockAccessKey);
        when(keyProvider.getSignKey("refreshSecret")).thenReturn(mockRefreshKey);

        jwtService = new JwtServiceImpl(keyProvider, properties);
    }

    @Nested
    class RefreshTokenTests {

        private final Long userId = 1L;
        private final UUID userUuid = UUID.randomUUID();
        private final String email = "test@mail.com";

        @Test
        void generateRefreshToken_shouldCreateValidToken() {
            String token = jwtService.generateRefreshToken(userUuid.toString(), email);

            String extractedId = jwtService.extractUserIdFromRefreshToken(token);
            String extractedEmail = jwtService.extractEmailFromRefreshToken(token);
            assertThat(token).isNotNull();
            assertThat(extractedId).isEqualTo(userUuid.toString());
            assertThat(extractedEmail).isEqualTo(email);
        }

        @Test
        void extractEmailFromRefreshToken_shouldReturnEmail() {
            String token = jwtService.generateRefreshToken(userId.toString(), email);

            String expectingEmail = jwtService.extractEmailFromRefreshToken(token);

            assertThat(expectingEmail).isNotNull();
            assertThat(expectingEmail).isEqualTo(email);
        }

        @Test
        void extractEmailFromRefreshToken_shouldThrowExceptionWhenTokenIsInvalid() {
            assertThatThrownBy(() -> jwtService.extractEmailFromRefreshToken("invalid.refresh.token"))
                    .isInstanceOf(MalformedJwtException.class);
        }

        @Test
        void extractUserIdFromRefreshToken_shouldReturnUserId() {
            String token = jwtService.generateRefreshToken(userUuid.toString(), email);

            String expectingUserId = jwtService.extractUserIdFromRefreshToken(token);

            assertThat(expectingUserId).isNotNull();
            assertThat(expectingUserId).isEqualTo(userUuid.toString());
        }

        @Test
        void extractUserIdFromRefreshToken_shouldThrowExceptionWhenTokenIsInvalid() {
            assertThatThrownBy(() -> jwtService.extractUserIdFromRefreshToken("invalid.refresh.token"))
                    .isInstanceOf(MalformedJwtException.class);
        }

        @Test
        void isRefreshTokenValid_shouldReturnTrue() {
            String token = jwtService.generateRefreshToken(userId.toString(), email);

            boolean isTokenValid = jwtService.isRefreshTokenValid(token);

            assertThat(isTokenValid).isTrue();
        }

        @Test
        void isRefreshTokenValid_shouldThrowExceptionWhenTokenIsInvalid() {
            boolean isTokenValid = jwtService.isRefreshTokenValid("invalidToken");

            assertThat(isTokenValid).isFalse();
        }

        @Test
        void isRefreshTokenExpired_shouldReturnFalseWhenTokenIsNotExpired() {
            String token = jwtService.generateRefreshToken(userId.toString(), email);

            boolean isTokenExpired = jwtService.isRefreshTokenExpired(token);

            assertThat(isTokenExpired).isFalse();
        }

        @Test
        void isRefreshTokenExpired_shouldThrowExceptionWhenTokenIsExpired() {
            Instant past = Instant.now().minusSeconds(3600);
            Date issuedAt = Date.from(past);
            Date expiredAt = Date.from(past.plusSeconds(30));

            String expiredToken = Jwts.builder()
                    .setSubject(email)
                    .claim("id", userId)
                    .setIssuedAt(issuedAt)
                    .setExpiration(expiredAt)
                    .signWith(mockRefreshKey, SignatureAlgorithm.HS256)
                    .compact();

            assertThatThrownBy(() -> jwtService.isRefreshTokenExpired(expiredToken))
                    .isInstanceOf(ExpiredJwtException.class);
        }
    }

    @Nested
    class AccessTokenTests {

        private final UUID userId = UUID.randomUUID();
        private final String email = "test@mail.com";

        @Test
        void generateAccessToken_shouldCreateValidToken() {
            String token = jwtService.generateAccessToken(userId.toString(), email);

            String extractedId = jwtService.extractUserIdFromAccessToken(token);
            String extractedEmail = jwtService.extractEmailFromAccessToken(token);
            assertThat(token).isNotNull();
            assertThat(extractedId).isEqualTo(userId.toString());
            assertThat(extractedEmail).isEqualTo(email);
        }

        @Test
        void authenticateAccessToken_shouldReturnAuthentication() {
            String token = jwtService.generateAccessToken(userId.toString(), email);

            Authentication auth = jwtService.authenticateAccessToken(token);

            assertThat(auth).isNotNull();
            assertThat(auth).isInstanceOf(UsernamePasswordAuthenticationToken.class);
            assertThat(auth.getPrincipal()).isEqualTo(userId);
            assertThat(auth.getCredentials()).isNull();
            assertThat(auth.getAuthorities()).isEqualTo(Collections.emptyList());
        }

        @Test
        void authenticateAccessToken_shouldThrowExceptionWhenTokenIsNull() {
            assertThatThrownBy(() -> jwtService.authenticateAccessToken(null))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void authenticateAccessToken_shouldThrowExceptionWhenTokenIsInvalid() {
            assertThatThrownBy(() -> jwtService.authenticateAccessToken("invalidAccessToken"))
                    .isInstanceOf(MalformedJwtException.class);
        }

        @Test
        void extractEmailFromAccessToken_shouldReturnEmail() {
            String token = jwtService.generateAccessToken(userId.toString(), email);

            String expectingEmail = jwtService.extractEmailFromAccessToken(token);

            assertThat(expectingEmail).isNotNull();
            assertThat(expectingEmail).isEqualTo(email);
        }

        @Test
        void extractEmailFromAccessToken_shouldThrowExceptionWhenTokenIsInvalid() {
            assertThatThrownBy(() -> jwtService.extractEmailFromAccessToken("invalid.access.token"))
                    .isInstanceOf(MalformedJwtException.class);
        }

        @Test
        void extractUserIdFromAccessToken_shouldReturnUserId() {
            String token = jwtService.generateAccessToken(userId.toString(), email);

            String expectingUserId = jwtService.extractUserIdFromAccessToken(token);

            assertThat(expectingUserId).isNotNull();
            assertThat(expectingUserId).isEqualTo(userId.toString());
        }

        @Test
        void extractUserIdFromAccessToken_shouldThrowExceptionWhenTokenIsInvalid() {
            assertThatThrownBy(() -> jwtService.extractUserIdFromAccessToken("invalid.access.token"))
                    .isInstanceOf(MalformedJwtException.class);
        }

        @Test
        void isAccessTokenValid_shouldReturnTrue() {
            String token = jwtService.generateAccessToken(userId.toString(), email);

            boolean isTokenValid = jwtService.isAccessTokenValid(token);

            assertThat(isTokenValid).isTrue();
        }

        @Test
        void isAccessTokenValid_shouldThrowExceptionWhenTokenIsInvalid() {
            boolean isTokenValid = jwtService.isAccessTokenValid("invalidToken");

            assertThat(isTokenValid).isFalse();
            assertThatThrownBy(() -> jwtService.isAccessTokenExpired("invalidToken"))
                    .isInstanceOf(RuntimeException.class);
        }

        @Test
        void isAccessTokenExpired_shouldReturnFalseWhenTokenIsNotExpired() {
            String token = jwtService.generateAccessToken(userId.toString(), email);

            boolean isTokenExpired = jwtService.isAccessTokenExpired(token);

            assertThat(isTokenExpired).isFalse();
        }

        @Test
        void isAccessTokenExpired_shouldThrowExceptionWhenTokenIsExpired() {
            Instant past = Instant.now().minusSeconds(3600);
            Date issuedAt = Date.from(past);
            Date expiredAt = Date.from(past.plusSeconds(30));

            String expiredToken = Jwts.builder()
                    .setSubject(email)
                    .claim("id", userId)
                    .setIssuedAt(issuedAt)
                    .setExpiration(expiredAt)
                    .signWith(mockAccessKey, SignatureAlgorithm.HS256)
                    .compact();

            assertThatThrownBy(() -> jwtService.isAccessTokenExpired(expiredToken))
                    .isInstanceOf(ExpiredJwtException.class);
        }
    }
}
