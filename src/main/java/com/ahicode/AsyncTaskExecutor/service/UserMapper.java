package com.ahicode.AsyncTaskExecutor.service;

import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserDto;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "authorities", ignore = true)
    @Mapping(target = "password", ignore = true)
    UserEntity toEntity(RegisterRequest request);

    UserDto toDto(UserEntity entity);

    AuthResponse toAuthResponse(UserDto userDto, String accessToken, String refreshToken);
}
