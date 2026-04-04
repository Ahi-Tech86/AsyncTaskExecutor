package com.ahicode.AsyncTaskExecutor.service.mapper;

import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserResponse;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "authorities", ignore = true)
    @Mapping(target = "password", ignore = true)
    UserEntity toEntity(RegisterRequest request);

    @Mapping(target = "uuid", source = "publicId")
    UserResponse toDto(UserEntity entity);

    AuthResponse toAuthResponse(UserResponse userResponse, String accessToken, String refreshToken);
}
