package com.ahicode.demo.controller;

import com.ahicode.AsyncTaskExecutor.Application;
import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.LoginRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserResponse;
import com.ahicode.AsyncTaskExecutor.service.auth.AuthService;
import com.ahicode.AsyncTaskExecutor.service.cookie.CookieService;
import io.github.cdimascio.dotenv.Dotenv;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@SpringBootTest(classes = Application.class)
@ContextConfiguration(classes = Application.class)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CookieService cookieService;
    @MockitoBean
    private AuthService authService;

    @BeforeAll
    static void setupAll() {
        Dotenv dotenv = Dotenv.load();

        dotenv.entries().forEach(
                entry -> System.setProperty(entry.getKey(), entry.getValue())
        );
    }

    @Nested
    class RegisterTests {
        @Test
        void register_ShouldReturnUser_whenRequestIsValid() throws Exception {
            UserResponse response = new UserResponse(UUID.randomUUID().toString(), "test@mail.com", "nick", LocalDateTime.now());

            when(authService.register(any(RegisterRequest.class))).thenReturn(response);

            mockMvc.perform(
                            post("/api/auth/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("""
                                            {
                                                "email": "example@gmail.com",
                                                "nickname": "nickname",
                                                "password": "password"
                                            }"""))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.email").value("test@mail.com"))
                    .andExpect(jsonPath("$.nickname").value("nick"))
                    .andExpect(jsonPath("$.create_at").exists());

            verify(authService, times(1)).register(any(RegisterRequest.class));
        }

        @Test
        void register_ShouldThrowException_whenEmailInRequestIsInvalid() throws Exception {
            mockMvc.perform(
                            post("/api/auth/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("""
                                            {
                                                "email": "examplegmail.com",
                                                "nickname": "nickname",
                                                "password": "password"
                                            }"""))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    class LoginTests {
        @Test
        void login_ShouldReturnUser_whenLoginOperationSuccessful() throws Exception {
            UserResponse userResponse = new UserResponse(UUID.randomUUID().toString(), "example@mail.com", "nick", LocalDateTime.now());
            AuthResponse response = new AuthResponse(userResponse, "accessToken", "refreshToken");
            Cookie accessTokenCookie = new Cookie("accessToken", "just-random-cookie-value");
            Cookie refreshTokenCookie = new Cookie("refreshToken", "just-random-cookie-value");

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
                    .andExpect(jsonPath("$.email").value(userResponse.email()))
                    .andExpect(jsonPath("$.nickname").value(userResponse.nickname()))
                    .andExpect(jsonPath("$.create_at").exists())
                    .andExpect(cookie().exists("accessToken"))
                    .andExpect(cookie().value("accessToken", "just-random-cookie-value"))
                    .andExpect(cookie().exists("refreshToken"))
                    .andExpect(cookie().value("refreshToken", "just-random-cookie-value"));

            verify(authService, times(1)).login(any(LoginRequest.class));
        }

        @Test
        void login_ShouldThrowException_whenRequestDataIsInvalid() throws Exception {
            mockMvc.perform(
                            post("/api/auth/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("""
                                            {
                                                "email": "examplemail.com",
                                                "password": "1234567890abc"
                                            }"""))
                    .andExpect(status().isBadRequest());
        }
    }
}
