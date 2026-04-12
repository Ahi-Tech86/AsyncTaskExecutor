package com.ahicode.AsyncTaskExecutor.slice.controller;

import com.ahicode.AsyncTaskExecutor.config.TestCacheConfiguration;
import com.ahicode.AsyncTaskExecutor.config.TestSecurityConfiguration;
import com.ahicode.AsyncTaskExecutor.controllers.AuthController;
import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.LoginRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserResponse;
import com.ahicode.AsyncTaskExecutor.service.auth.AuthService;
import com.ahicode.AsyncTaskExecutor.service.cookie.CookieService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import({TestCacheConfiguration.class, TestSecurityConfiguration.class})
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;
    @MockitoBean
    private CookieService cookieService;

    @Nested
    class RegisterTests {
        @Test
        void register_ValidRequest_ReturnCreated() throws Exception {
            RegisterRequest request = new RegisterRequest("test@mail.com", "nick", "password");
            UserResponse response = new UserResponse(UUID.randomUUID().toString(), "test@mail.com", "nick", LocalDateTime.now());

            when(authService.register(request)).thenReturn(response);

            mockMvc.perform(
                            post("/api/auth/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("""
                                            {
                                                "email": "test@mail.com",
                                                "nickname": "nick",
                                                "password": "password"
                                            }"""))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.uuid").exists())
                    .andExpect(jsonPath("$.email").value("test@mail.com"))
                    .andExpect(jsonPath("$.nickname").value("nick"))
                    .andExpect(jsonPath("$.create_at").exists());

            verify(authService).register(any(RegisterRequest.class));
        }

        @Test
        void register_InvalidRequest_ReturnBadRequest() throws Exception {
            mockMvc.perform(
                            post("/api/auth/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("""
                                            {
                                                "email": "testmail.com",
                                                "nickname": "nick",
                                                "password": "password"
                                            }"""))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void register_InvalidRequest_ReturnConflict() throws Exception {
            when(authService.register(any(RegisterRequest.class)))
                    .thenThrow(new AppException("User with email already exists", HttpStatus.CONFLICT));

            mockMvc.perform(
                            post("/api/auth/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("""
                                            {
                                                "email": "existing@mail.com",
                                                "nickname": "nick",
                                                "password": "password"
                                            }"""))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    class LoginTests {

        @Test
        void login_ValidRequest_ReturnOk() throws Exception {
            UserResponse userResponse = new UserResponse(
                    UUID.randomUUID().toString(), "test@mail.com", "nick", LocalDateTime.now()
            );
            AuthResponse response = new AuthResponse(userResponse, "accessToken", "refreshToken");
            Cookie accessTokenCookie = new Cookie("accessToken", "just-a-random-access-token-cookie");
            Cookie refreshTokenCookie = new Cookie("refreshToken", "just-a-random-refresh-token-cookie");

            when(authService.login(any(LoginRequest.class))).thenReturn(response);
            when(cookieService.createAccessTokenCookie("accessToken")).thenReturn(accessTokenCookie);
            when(cookieService.createRefreshTokenCookie("refreshToken")).thenReturn(refreshTokenCookie);

            mockMvc.perform(
                            post("/api/auth/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("""
                                            {
                                                "email": "example@mail.com",
                                                "password": "1234567890abc"
                                            }"""))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.uuid").value(userResponse.uuid()))
                    .andExpect(jsonPath("$.email").value(userResponse.email()))
                    .andExpect(jsonPath("$.nickname").value(userResponse.nickname()))
                    .andExpect(jsonPath("$.create_at").exists())
                    .andExpect(cookie().exists("accessToken"))
                    .andExpect(cookie().value("accessToken", "just-a-random-access-token-cookie"))
                    .andExpect(cookie().exists("refreshToken"))
                    .andExpect(cookie().value("refreshToken", "just-a-random-refresh-token-cookie"));

            verify(authService, times(1)).login(any(LoginRequest.class));
        }

        @Test
        void login_InvalidRequest_ReturnBadRequest() throws Exception {
            mockMvc.perform(
                            post("/api/auth/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("""
                                            {
                                                "email": "",
                                                "password": "1234567890abc"
                                            }"""))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void login_InvalidRequest_ReturnUnauthorized() throws Exception {
            when(authService.login(any(LoginRequest.class)))
                    .thenThrow(new AppException("Incorrect password", HttpStatus.UNAUTHORIZED));

            mockMvc.perform(
                            post("/api/auth/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("""
                                            {
                                                "email": "test@mail.com",
                                                "password": "incorrect-password"
                                            }"""))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    class RefreshAccessTokenTests {

        @Test
        void refreshAccessToken_ValidRequest_ReturnOk() throws Exception {
            doNothing().when(authService)
                    .refreshAccessToken(any(HttpServletRequest.class), any(HttpServletResponse.class));

            ResultActions result = mockMvc.perform(post("/api/auth/refresh"));

            result.andExpect(status().isOk());
            verify(authService, times(1))
                    .refreshAccessToken(any(HttpServletRequest.class), any(HttpServletResponse.class));
        }

        @Test
        void refreshAccessToken_InvalidRefreshToken_ReturnUnauthorized() throws Exception {
            doThrow(new AppException("Refresh token is invalid or missing", HttpStatus.UNAUTHORIZED))
                    .when(authService).refreshAccessToken(any(HttpServletRequest.class), any(HttpServletResponse.class));

            ResultActions result = mockMvc.perform(post("/api/auth/refresh"));

            result.andExpect(status().isUnauthorized());
            verify(authService, times(1))
                    .refreshAccessToken(any(HttpServletRequest.class), any(HttpServletResponse.class));
        }

        @Test
        void refreshAccessToken_ExpiredRefreshToken_ReturnUnauthorized() throws Exception {
            doThrow(new AppException("Refresh token expired, please log in again", HttpStatus.UNAUTHORIZED))
                    .when(authService).refreshAccessToken(any(HttpServletRequest.class), any(HttpServletResponse.class));

            ResultActions result = mockMvc.perform(post("/api/auth/refresh"));

            result.andExpect(status().isUnauthorized());
            verify(authService, times(1))
                    .refreshAccessToken(any(HttpServletRequest.class), any(HttpServletResponse.class));
        }
    }

    @Nested
    class LogoutTests {

        @Test
        void logout_ShouldReturnNoContent() throws Exception {
            Cookie emptyRefreshTokenCookie = new Cookie("refreshToken", "");
            emptyRefreshTokenCookie.setMaxAge(0);
            emptyRefreshTokenCookie.setPath("/");

            Cookie emptyAccessTokenCookie = new Cookie("accessToken", "");
            emptyAccessTokenCookie.setMaxAge(0);
            emptyAccessTokenCookie.setPath("/");

            when(cookieService.createEmptyRefreshTokenCookie()).thenReturn(emptyRefreshTokenCookie);
            when(cookieService.createEmptyAccessTokenCookie()).thenReturn(emptyAccessTokenCookie);

            ResultActions result = mockMvc.perform(post("/api/auth/logout"));

            result.andExpect(status().isNoContent());
            verify(cookieService, times(1)).createEmptyRefreshTokenCookie();
            verify(cookieService, times(1)).createEmptyAccessTokenCookie();
        }
    }
}
