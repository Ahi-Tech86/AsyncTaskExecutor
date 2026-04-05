package com.ahicode.AsyncTaskExecutor.service.auth;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.LoginRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserResponse;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import com.ahicode.AsyncTaskExecutor.repositories.UserRepository;
import com.ahicode.AsyncTaskExecutor.service.cookie.CookieService;
import com.ahicode.AsyncTaskExecutor.service.jwt.JwtService;
import com.ahicode.AsyncTaskExecutor.service.mapper.UserMapper;
import com.ahicode.AsyncTaskExecutor.service.validation.UserValidationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserValidationService validationService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final CookieService cookieService;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    private static final String REFRESH_TOKEN_COOKIE_NAME = "refreshToken";

    @Override
    public UserResponse register(RegisterRequest requestBody) {
        String email = requestBody.email();
        String nickname = requestBody.nickname();

        validationService.isEmailUnique(email);
        validationService.isNicknameUnique(nickname);

        UserEntity entity = userMapper.toEntity(requestBody);
        entity.setCreateAt(LocalDateTime.now());
        entity.setPassword(passwordEncoder.encode(requestBody.password()));

        UserEntity savedUser = userRepository.save(entity);

        return userMapper.toDto(savedUser);
    }

    @Override
    public AuthResponse login(LoginRequest requestBody) {
        String email = requestBody.email();

        UserEntity user = validationService.isUserExistsByEmail(email);

        if (passwordEncoder.matches(requestBody.password(), user.getPassword())) {
            String jwtAccessToken = jwtService.generateAccessToken(user.getPublicId().toString(), user.getEmail());
            String jwtRefreshToken = jwtService.generateRefreshToken(user.getPublicId().toString(), user.getEmail());
            UserResponse userResponse = userMapper.toDto(user);

            log.info("Successful login to {} account", email);

            return userMapper.toAuthResponse(userResponse, jwtAccessToken, jwtRefreshToken);
        } else {
            log.warn("Attempt to log with incorrect password to {} account", email);
            throw new AppException("Incorrect password", HttpStatus.UNAUTHORIZED);
        }
    }

    @Override
    public void refreshAccessToken(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = cookieService.extractTokenFromCookie(request, REFRESH_TOKEN_COOKIE_NAME);

        if (refreshToken == null || !jwtService.isRefreshTokenValid(refreshToken)) {
            log.warn("Invalid or missing refresh token");
            throw new AppException("Refresh token is invalid or missing", HttpStatus.UNAUTHORIZED);
        }

        if (jwtService.isRefreshTokenExpired(refreshToken)) {
            log.warn("Expired refresh token");
            throw new AppException("Refresh token expired, please log in again", HttpStatus.UNAUTHORIZED);
        }

        String userId = jwtService.extractUserIdFromRefreshToken(refreshToken);
        String email = jwtService.extractEmailFromRefreshToken(refreshToken);
        String accessToken = jwtService.generateAccessToken(userId, email);
        log.info("Generated new access token for user {}", email);

        response.addCookie(cookieService.createAccessTokenCookie(accessToken));
    }
}
