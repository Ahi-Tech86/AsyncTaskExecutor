package com.ahicode.demo.service;

import com.ahicode.AsyncTaskExecutor.service.cookie.CookieService;
import com.ahicode.AsyncTaskExecutor.service.cookie.CookieServiceImpl;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.util.WebUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

@ExtendWith(MockitoExtension.class)
public class CookieServiceImplTest {

    private static final String REFRESH_TOKEN_COOKIE_NAME = "refreshToken";
    private static final String ACCESS_TOKEN_COOKIE_NAME = "accessToken";

    private static final Long REFRESH_TOKEN_EXPIRATION_MS = 604800000L;
    private static final Long ACCESS_TOKEN_EXPIRATION_MS = 900000L;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private CookieServiceImpl cookieService;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(cookieService, "refreshTokenExpirationMs", REFRESH_TOKEN_EXPIRATION_MS);
        ReflectionTestUtils.setField(cookieService, "accessTokenExpirationMs", ACCESS_TOKEN_EXPIRATION_MS);
    }

    @Test
    void createAccessTokenCookie_ShouldReturnCookie() {
        String token = "test-token-cookie-value";

        Cookie cookie = cookieService.createAccessTokenCookie(token);

        assertThat(cookie).isNotNull();
        assertThat(cookie.getName()).isEqualTo(ACCESS_TOKEN_COOKIE_NAME);
        assertThat(cookie.isHttpOnly()).isEqualTo(true);
        assertThat(cookie.getPath()).isEqualTo("/");
        assertThat(cookie.getMaxAge()).isGreaterThan(0);
    }

    @Test
    void createRefreshTokenCookie_ShouldReturnCookie() {
        String token = "test-token-cookie-value";

        Cookie cookie = cookieService.createRefreshTokenCookie(token);

        assertThat(cookie).isNotNull();
        assertThat(cookie.getName()).isEqualTo(REFRESH_TOKEN_COOKIE_NAME);
        assertThat(cookie.isHttpOnly()).isEqualTo(true);
        assertThat(cookie.getPath()).isEqualTo("/");
        assertThat(cookie.getMaxAge()).isGreaterThan(0);
    }

    @Test
    void createEmptyAccessTokenCookie_ShouldReturnCookie() {
        Cookie cookie = cookieService.createEmptyAccessTokenCookie();

        assertThat(cookie).isNotNull();
        assertThat(cookie.getName()).isEqualTo(ACCESS_TOKEN_COOKIE_NAME);
        assertThat(cookie.isHttpOnly()).isEqualTo(true);
        assertThat(cookie.getPath()).isEqualTo("/");
        assertThat(cookie.getMaxAge()).isEqualTo(0);
    }

    @Test
    void createEmptyRefreshTokenCookie_ShouldReturnCookie() {
        Cookie cookie = cookieService.createEmptyRefreshTokenCookie();

        assertThat(cookie).isNotNull();
        assertThat(cookie.getName()).isEqualTo(REFRESH_TOKEN_COOKIE_NAME);
        assertThat(cookie.isHttpOnly()).isEqualTo(true);
        assertThat(cookie.getPath()).isEqualTo("/");
        assertThat(cookie.getMaxAge()).isEqualTo(0);
    }

    @Test
    void extractTokenFromCookie_ShouldReturnCookie() {
        String expectedToken = "test-token";
        Cookie cookie = new Cookie("accessToken", expectedToken);

        try (MockedStatic<WebUtils> webUtilsMockedStatic = mockStatic(WebUtils.class)) {
            webUtilsMockedStatic.when(() -> WebUtils.getCookie(request, "accessToken"))
                    .thenReturn(cookie);

            String result = cookieService.extractTokenFromCookie(request, "accessToken");

            assertThat(result).isEqualTo(expectedToken);
        }
    }

    @Test
    void extractTokenFromCookie_ShouldReturnNull() {
        try (MockedStatic<WebUtils> webUtilsMockedStatic = mockStatic(WebUtils.class)) {
            webUtilsMockedStatic.when(() -> WebUtils.getCookie(request, "accessToken"))
                    .thenReturn(null);

            String result = cookieService.extractTokenFromCookie(request, "accessToken");

            assertThat(result).isNull();
        }
    }
}
