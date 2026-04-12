package com.ahicode.AsyncTaskExecutor.unit.service;

import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserResponse;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import com.ahicode.AsyncTaskExecutor.service.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class UserMapperTest {

    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    @Test
    void toEntity_shouldMapRegisterRequestToUserEntityIgnoringPasswordAndAuthorities() {
        String email = "test@mail.com";
        String nickname = "test_nickname";
        String password = "test_password";
        RegisterRequest request = new RegisterRequest(email, nickname, password);

        UserEntity expectedUser = userMapper.toEntity(request);

        assertThat(expectedUser).isNotNull();
        assertThat(expectedUser.getEmail()).isEqualTo(email);
        assertThat(expectedUser.getNickname()).isEqualTo(nickname);
        assertThat(expectedUser.getPassword()).isNull();
        assertThat(expectedUser.getId()).isNull();
        assertThat(expectedUser.getCreateAt()).isNull();
        assertThat(expectedUser.getPublicId()).isNull();
    }

    @Test
    void toDto_shouldMapUserEntityToUserDto() {
        String email = "test@mail.com";
        String nickname = "testNickname";
        LocalDateTime createAt = LocalDateTime.of(2007, 7, 7, 7, 7);
        UUID uuid = UUID.randomUUID();
        UserEntity entity = new UserEntity(
                1L, email, nickname,
                "testPassword", createAt, uuid
        );

        UserResponse expectedDto = userMapper.toDto(entity);

        assertThat(expectedDto).isNotNull();
        assertThat(expectedDto.email()).isEqualTo(email);
        assertThat(expectedDto.nickname()).isEqualTo(nickname);
        assertThat(expectedDto.createAt()).isEqualTo(createAt);
        assertThat(expectedDto.uuid()).isEqualTo(uuid.toString());
    }

    @Test
    void toAuthResponse_shouldCreateResponseWithTokensAndUserDto() {
        UserResponse dto = new UserResponse(
                UUID.randomUUID().toString(),
                "test@mail.com",
                "nickname",
                LocalDateTime.of(2007, 7, 7, 6, 5)
        );
        String accessToken = "accessToken";
        String refreshToken = "refreshToken";

        AuthResponse expectedResponse = userMapper.toAuthResponse(dto, accessToken, refreshToken);

        assertThat(expectedResponse).isNotNull();
        assertThat(expectedResponse.userResponse()).isEqualTo(dto);
        assertThat(expectedResponse.accessToken()).isEqualTo(accessToken);
        assertThat(expectedResponse.refreshToken()).isEqualTo(refreshToken);
    }
}
