package com.ahicode.AsyncTaskExecutor.unit.service;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.LoginRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserResponse;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import com.ahicode.AsyncTaskExecutor.repositories.UserRepository;
import com.ahicode.AsyncTaskExecutor.service.auth.AuthServiceImpl;
import com.ahicode.AsyncTaskExecutor.service.cookie.CookieService;
import com.ahicode.AsyncTaskExecutor.service.jwt.JwtService;
import com.ahicode.AsyncTaskExecutor.service.mapper.UserMapper;
import com.ahicode.AsyncTaskExecutor.service.validation.UserValidationService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    @InjectMocks private AuthServiceImpl service;

    @Mock private UserValidationService validationService;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CookieService cookieService;
    @Mock private UserRepository repository;
    @Mock private JwtService jwtService;
    @Mock private UserMapper userMapper;

    private final String email = "test@mail.com";
    private final String nickname = "nickname";
    private final String rawPassword = "password";
    private final String encodedPassword = "encoded-password";
    private final String validRefreshTokenValue = "refresh.token.value";
    private final String accessTokenValue = "access.token.value";

    @Nested
    class RegisterTests {

        @Test
        void register_ShouldReturnUserResponse() {
            RegisterRequest request = new RegisterRequest(email, nickname, rawPassword);

            UserEntity entityBeforeSave = new UserEntity();
            entityBeforeSave.setEmail(email);
            entityBeforeSave.setNickname(nickname);
            entityBeforeSave.setPassword(null);
            entityBeforeSave.setCreateAt(null);

            UserEntity savedEntity = new UserEntity();
            savedEntity.setPublicId(UUID.randomUUID());
            savedEntity.setEmail(email);
            savedEntity.setNickname(nickname);
            savedEntity.setPassword(encodedPassword);
            savedEntity.setCreateAt(LocalDateTime.now());

            UserResponse expectedResponse = new UserResponse(
                    savedEntity.getPublicId().toString(),
                    email,
                    nickname,
                    savedEntity.getCreateAt()
            );

            doNothing().when(validationService).isEmailUnique(email);
            doNothing().when(validationService).isNicknameUnique(nickname);
            when(userMapper.toEntity(request)).thenReturn(entityBeforeSave);
            when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
            when(repository.save(any(UserEntity.class))).thenReturn(savedEntity);
            when(userMapper.toDto(savedEntity)).thenReturn(expectedResponse);

            UserResponse actualResponse = service.register(request);

            assertNotNull(actualResponse);
            assertEquals(expectedResponse.uuid(), actualResponse.uuid());
            assertEquals(expectedResponse.email(), actualResponse.email());
            assertEquals(expectedResponse.nickname(), actualResponse.nickname());
            assertEquals(expectedResponse.createAt(), actualResponse.createAt());

            ArgumentCaptor<UserEntity> entityCaptor = ArgumentCaptor.forClass(UserEntity.class);
            verify(repository).save(entityCaptor.capture());
            UserEntity capturedEntity = entityCaptor.getValue();

            assertNotNull(capturedEntity.getCreateAt());
            assertEquals(encodedPassword, capturedEntity.getPassword());

            verify(validationService).isEmailUnique(email);
            verify(validationService).isNicknameUnique(nickname);
            verify(userMapper).toEntity(request);
            verify(passwordEncoder).encode(rawPassword);
            verify(userMapper).toDto(savedEntity);
        }

        @Test
        void register_ShouldThrowException_WhenEmailIsNotUnique() {
            String notUniqueEmail = "not-unique@mail.com";
            RegisterRequest request = new RegisterRequest(notUniqueEmail, nickname, rawPassword);

            doThrow(new AppException("User with email already exists", HttpStatus.CONFLICT))
                    .when(validationService).isEmailUnique(notUniqueEmail);

            AppException expectedException = assertThrows(AppException.class, () -> service.register(request));

            assertEquals("User with email already exists", expectedException.getMessage());
            assertEquals(HttpStatus.CONFLICT, expectedException.getHttpStatus());

            verify(validationService, never()).isNicknameUnique(any());
            verify(repository, never()).save(any());
        }

        @Test
        void register_ShouldThrowException_WhenNicknameIsNotUnique() {
            String notUniqueNickname = "not-unique-nickname";
            RegisterRequest request = new RegisterRequest(email, notUniqueNickname, rawPassword);

            doNothing().when(validationService).isEmailUnique(email);
            doThrow(new AppException("User with nickname already exists", HttpStatus.CONFLICT))
                    .when(validationService).isNicknameUnique(notUniqueNickname);

            AppException expectedException = assertThrows(AppException.class, () -> service.register(request));

            assertEquals("User with nickname already exists", expectedException.getMessage());
            assertEquals(HttpStatus.CONFLICT, expectedException.getHttpStatus());

            verify(validationService).isEmailUnique(email);
            verify(repository, never()).save(any());
        }
    }

    @Nested
    class LoginTests {

        @Test
        void login_ShouldReturnAuthResponse() {
            LoginRequest request = new LoginRequest(email, rawPassword);

            UserEntity user = new UserEntity(
                    1L,
                    email,
                    nickname,
                    encodedPassword,
                    LocalDateTime.of(2025, 2, 5, 2, 5),
                    UUID.randomUUID()
            );

            UserResponse userResponse = new UserResponse(
                    user.getPublicId().toString(),
                    user.getEmail(),
                    user.getNickname(),
                    user.getCreateAt()
            );

            AuthResponse expectedAuthResponse = new AuthResponse(userResponse, accessTokenValue, validRefreshTokenValue);

            when(validationService.isUserExistsByEmail(email)).thenReturn(user);
            when(passwordEncoder.matches(request.password(), user.getPassword())).thenReturn(Boolean.TRUE);
            when(jwtService.generateRefreshToken(user.getPublicId().toString(), user.getEmail()))
                    .thenReturn(validRefreshTokenValue);
            when(jwtService.generateAccessToken(user.getPublicId().toString(), user.getEmail()))
                    .thenReturn(accessTokenValue);
            when(userMapper.toDto(user)).thenReturn(userResponse);
            when(userMapper.toAuthResponse(userResponse, accessTokenValue, validRefreshTokenValue)).thenReturn(expectedAuthResponse);

            AuthResponse actualAuthResponse = service.login(request);

            assertNotNull(actualAuthResponse);
            assertEquals(actualAuthResponse.userResponse().uuid(), expectedAuthResponse.userResponse().uuid());
            assertEquals(actualAuthResponse.userResponse().email(), expectedAuthResponse.userResponse().email());
            assertEquals(actualAuthResponse.userResponse().nickname(), expectedAuthResponse.userResponse().nickname());
            assertEquals(actualAuthResponse.userResponse().createAt(), expectedAuthResponse.userResponse().createAt());
            assertEquals(actualAuthResponse.refreshToken(), expectedAuthResponse.refreshToken());
            assertEquals(actualAuthResponse.accessToken(), expectedAuthResponse.accessToken());

            verify(validationService).isUserExistsByEmail(email);
            verify(passwordEncoder).matches(request.password(), user.getPassword());
            verify(jwtService).generateRefreshToken(user.getPublicId().toString(), user.getEmail());
            verify(jwtService).generateAccessToken(user.getPublicId().toString(), user.getEmail());
            verify(userMapper).toDto(user);
            verify(userMapper).toAuthResponse(userResponse, accessTokenValue, validRefreshTokenValue);
        }

        @Test
        void login_ShouldThrowException_WhenUserDoesNotExists() {
            String notExistingEmail = "not-existing-email@mail.com";
            LoginRequest request = new LoginRequest(notExistingEmail, rawPassword);

            doThrow(new AppException("User with email doesn't exists", HttpStatus.NOT_FOUND))
                    .when(validationService).isUserExistsByEmail(notExistingEmail);

            AppException expectedException = assertThrows(AppException.class, () -> service.login(request));

            assertEquals("User with email doesn't exists", expectedException.getMessage());
            assertEquals(HttpStatus.NOT_FOUND, expectedException.getHttpStatus());
        }

        @Test
        void login_ShouldThrowException_WhenPasswordDoesNotMatch() {
            String rawIncorrectPassword = "incorrect-password";
            LoginRequest request = new LoginRequest(email, rawIncorrectPassword);

            UserEntity user = new UserEntity(
                    1L,
                    email,
                    nickname,
                    encodedPassword,
                    LocalDateTime.of(2025, 2, 5, 2, 5),
                    UUID.randomUUID()
            );

            when(validationService.isUserExistsByEmail(email)).thenReturn(user);
            when(passwordEncoder.matches(rawIncorrectPassword, user.getPassword())).thenReturn(Boolean.FALSE);

            AppException expectedException = assertThrows(AppException.class, () -> service.login(request));

            assertEquals("Incorrect password", expectedException.getMessage());
            assertEquals(HttpStatus.UNAUTHORIZED, expectedException.getHttpStatus());

            verify(validationService).isUserExistsByEmail(email);
            verify(passwordEncoder).matches(rawIncorrectPassword, user.getPassword());
        }
    }

    @Nested
    class RefreshAccessTokenTests {

        private final String REFRESH_TOKEN_COOKIE_NAME = "refreshToken";

        @Test
        void refreshAccessToken_ShouldReturnVoidAndPutAccessTokenCookie() {
            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpServletResponse response = mock(HttpServletResponse.class);
            Cookie accessTokenCookie = mock(Cookie.class);
            UUID userUuid = UUID.randomUUID();

            when(cookieService.extractTokenFromCookie(request, REFRESH_TOKEN_COOKIE_NAME))
                    .thenReturn(validRefreshTokenValue);
            when(jwtService.isRefreshTokenValid(validRefreshTokenValue)).thenReturn(Boolean.TRUE);
            when(jwtService.isRefreshTokenExpired(validRefreshTokenValue)).thenReturn(Boolean.FALSE);
            when(jwtService.extractUserIdFromRefreshToken(validRefreshTokenValue)).thenReturn(userUuid.toString());
            when(jwtService.extractEmailFromRefreshToken(validRefreshTokenValue)).thenReturn(email);
            when(jwtService.generateAccessToken(userUuid.toString(), email)).thenReturn(accessTokenValue);
            when(cookieService.createAccessTokenCookie(accessTokenValue)).thenReturn(accessTokenCookie);

            assertDoesNotThrow(() -> service.refreshAccessToken(request, response));

            verify(response).addCookie(accessTokenCookie);
            verify(cookieService).extractTokenFromCookie(request, REFRESH_TOKEN_COOKIE_NAME);
            verify(jwtService).isRefreshTokenValid(validRefreshTokenValue);
            verify(jwtService).isRefreshTokenExpired(validRefreshTokenValue);
            verify(jwtService).extractUserIdFromRefreshToken(validRefreshTokenValue);
            verify(jwtService).extractEmailFromRefreshToken(validRefreshTokenValue);
            verify(jwtService).generateAccessToken(userUuid.toString(), email);
            verify(cookieService).createAccessTokenCookie(accessTokenValue);
            verifyNoMoreInteractions(response, jwtService, cookieService);
        }

        @Test
        void refreshAccessToken_ShouldThrowException_WhenRefreshTokenCookieMissing() {
            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpServletResponse response = mock(HttpServletResponse.class);

            when(cookieService.extractTokenFromCookie(request, REFRESH_TOKEN_COOKIE_NAME)).thenReturn(null);

            AppException expectedException = assertThrows(
                    AppException.class, () -> service.refreshAccessToken(request, response)
            );

            assertEquals("Refresh token is invalid or missing", expectedException.getMessage());
            assertEquals(HttpStatus.UNAUTHORIZED, expectedException.getHttpStatus());

            verify(cookieService).extractTokenFromCookie(request, REFRESH_TOKEN_COOKIE_NAME);
        }

        @Test
        void refreshAccessToken_ShouldThrowException_WhenRefreshTokenIsInvalid() {
            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpServletResponse response = mock(HttpServletResponse.class);
            String invalidRefreshToken = "invalid.refresh.token.";

            when(cookieService.extractTokenFromCookie(request, REFRESH_TOKEN_COOKIE_NAME))
                    .thenReturn(invalidRefreshToken);
            when(jwtService.isRefreshTokenValid(invalidRefreshToken)).thenReturn(Boolean.FALSE);

            AppException expectedException = assertThrows(
                    AppException.class, () -> service.refreshAccessToken(request, response)
            );

            assertEquals("Refresh token is invalid or missing", expectedException.getMessage());
            assertEquals(HttpStatus.UNAUTHORIZED, expectedException.getHttpStatus());

            verify(cookieService).extractTokenFromCookie(request, REFRESH_TOKEN_COOKIE_NAME);
            verify(jwtService).isRefreshTokenValid(invalidRefreshToken);
        }

        @Test
        void refreshAccessToken_ShouldThrowException_WhenRefreshTokenIsExpired() {
            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpServletResponse response = mock(HttpServletResponse.class);
            String expiredRefreshTokenValue = "expired.refresh.token";

            when(cookieService.extractTokenFromCookie(request, REFRESH_TOKEN_COOKIE_NAME))
                    .thenReturn(expiredRefreshTokenValue);
            when(jwtService.isRefreshTokenValid(expiredRefreshTokenValue)).thenReturn(Boolean.TRUE);
            when(jwtService.isRefreshTokenExpired(expiredRefreshTokenValue)).thenReturn(Boolean.TRUE);

            AppException expectedException = assertThrows(
                    AppException.class, () -> service.refreshAccessToken(request, response)
            );

            assertEquals("Refresh token expired, please log in again", expectedException.getMessage());
            assertEquals(HttpStatus.UNAUTHORIZED, expectedException.getHttpStatus());

            verify(cookieService).extractTokenFromCookie(request, REFRESH_TOKEN_COOKIE_NAME);
            verify(jwtService).isRefreshTokenValid(expiredRefreshTokenValue);
            verify(jwtService).isRefreshTokenExpired(expiredRefreshTokenValue);
        }
    }
}
