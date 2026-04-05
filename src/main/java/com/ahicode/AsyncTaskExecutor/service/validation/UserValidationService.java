package com.ahicode.AsyncTaskExecutor.service.validation;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import com.ahicode.AsyncTaskExecutor.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserValidationService {

    private final UserRepository repository;

    public UserEntity isUserExistsByEmail(String email) {
        return repository.findByEmail(email).orElseThrow(
                () -> {
                    log.warn("Attempt to log into an account with non-existent email: {}", email);
                    return new AppException(
                            String.format("User with email %s doesn't exists", email),
                            HttpStatus.NOT_FOUND
                    );
                }
        );
    }

    @Cacheable(value = "userPublicIdToId", key = "#publicId")
    public Long getUserIdByPublicId(UUID publicId) {
        return repository.findIdByPublicId(publicId)
                .orElseThrow(() -> {
                    log.warn("User with publicId {} not found", publicId);
                    return new AppException(
                            "User not found",
                            HttpStatus.NOT_FOUND
                    );
                });
    }

    public void isEmailUnique(String email) {
        checkUniqueness(
                repository::findByEmail, "User with email %s is already exists",
                "email", email
        );
    }

    public void isNicknameUnique(String nickname) {
        checkUniqueness(
                repository::findByNickname, "User with nickname %s is already exists",
                "nickname", nickname
        );
    }

    private void checkUniqueness(
            final Function<String, Optional<UserEntity>> findFunction,
            final String errorMessage, final String varName,
            final String value
    ) {
        findFunction.apply(value)
                .ifPresent(
                        user -> {
                                log.warn("Attempt to register with an existing {}: {}", varName, value);
                                throw new AppException(
                                        String.format(errorMessage, value),
                                        HttpStatus.BAD_REQUEST
                                );
                        }
                );
    }
}
