package com.ahicode.AsyncTaskExecutor.service;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.LoginRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserDto;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import com.ahicode.AsyncTaskExecutor.repositories.UserRepository;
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
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public UserDto register(RegisterRequest requestBody) {
        String email = requestBody.email();
        String nickname = requestBody.nickname();

        validationService.isEmailUnique(email);
        validationService.isNicknameUnique(nickname);

        UserEntity entity = UserEntity.builder()
                .email(email)
                .nickname(nickname)
                .createAt(LocalDateTime.now())
                .build();
        entity.setPassword(passwordEncoder.encode(requestBody.password()));

        UserEntity savedUser = userRepository.save(entity);

        return UserDto.builder()
                .email(savedUser.getEmail())
                .nickname(savedUser.getNickname())
                .createAt(savedUser.getCreateAt())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest requestBody) {
        String email = requestBody.email();

        UserEntity user = validationService.isUserExistsByEmail(email);

        if (passwordEncoder.matches(requestBody.password(), user.getPassword())) {
            String jwtAccessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
            String jwtRefreshToken = jwtService.generateRefreshToken(user.getId(), user.getEmail());
            UserDto userDto = UserDto.builder()
                    .email(email)
                    .nickname(user.getNickname())
                    .createAt(user.getCreateAt())
                    .build();

            log.info("Successful login to {} account", email);

            return AuthResponse.builder()
                    .userDto(userDto)
                    .accessToken(jwtAccessToken)
                    .refreshToken(jwtRefreshToken)
                    .build();
        } else {
            log.warn("Attempt to log with incorrect password to {} account", email);
            throw new AppException("Incorrect password", HttpStatus.UNAUTHORIZED);
        }
    }
}
