package com.ahicode.demo;

import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserDto;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import com.ahicode.AsyncTaskExecutor.service.UserMapper;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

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
    }

    @Test
    void toDto_shouldMapUserEntityToUserDto() {
        String email = "test@mail.com";
        String nickname = "testNickname";
        LocalDateTime createAt = LocalDateTime.of(2007, 7, 7, 7, 7);
        UserEntity entity = new UserEntity(
                1L, email, nickname,
                "testPassword", createAt
        );

        UserDto expectedDto = userMapper.toDto(entity);

        assertThat(expectedDto).isNotNull();
        assertThat(expectedDto.email()).isEqualTo(email);
        assertThat(expectedDto.nickname()).isEqualTo(nickname);
        assertThat(expectedDto.createAt()).isEqualTo(createAt);
    }

    @Test
    void toAuthResponse_shouldCreateResponseWithTokensAndUserDto() {
        UserDto dto = new UserDto(
                "test@mail.com",
                "nickname",
                LocalDateTime.of(2007, 7, 7, 6, 5)
        );
        String accessToken = "accessToken";
        String refreshToken = "refreshToken";

        AuthResponse expectedResponse = userMapper.toAuthResponse(dto, accessToken, refreshToken);

        assertThat(expectedResponse).isNotNull();
        assertThat(expectedResponse.userDto()).isEqualTo(dto);
        assertThat(expectedResponse.accessToken()).isEqualTo(accessToken);
        assertThat(expectedResponse.refreshToken()).isEqualTo(refreshToken);
    }
}
