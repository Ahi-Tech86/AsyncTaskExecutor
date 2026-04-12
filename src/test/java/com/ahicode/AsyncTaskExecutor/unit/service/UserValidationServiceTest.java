package com.ahicode.AsyncTaskExecutor.unit.service;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import com.ahicode.AsyncTaskExecutor.repositories.UserRepository;
import com.ahicode.AsyncTaskExecutor.service.validation.UserValidationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserValidationServiceTest {

    @Mock
    private UserRepository repository;
    @InjectMocks
    private UserValidationService service;

    @Test
    void isUserExistsByEmail_ShouldReturnExistentUser() {
        String email = "test@mail.com";
        UserEntity expectedUser = new UserEntity(
                1L, email, "nickname", "password", LocalDateTime.now(), UUID.randomUUID()
        );
        when(repository.findByEmail(email)).thenReturn(Optional.of(expectedUser));

        UserEntity user = service.isUserExistsByEmail(email);

        assertThat(user.getId()).isEqualTo(expectedUser.getId());
        assertThat(user.getEmail()).isEqualTo(expectedUser.getEmail());
        assertThat(user.getNickname()).isEqualTo(expectedUser.getNickname());
        assertThat(user.getPassword()).isEqualTo(expectedUser.getPassword());
        assertThat(user.getCreateAt()).isEqualTo(expectedUser.getCreateAt());
        verify(repository, times(1)).findByEmail(email);
    }

    @Test
    void isUserExistsByEmail_ShouldThrowExceptionWhenUserDoesNotExists() {
        String email = "test@mail.com";
        when(repository.findByEmail(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.isUserExistsByEmail(email))
                .isInstanceOf(AppException.class)
                .hasMessageContaining(email);

        verify(repository, times(1)).findByEmail(email);
    }

    @Test
    void getUserIdByPublicId_ShouldReturnUserIdWhenUserExists() {
        Long userId = 1L;
        UUID uuid = UUID.randomUUID();
        when(repository.findIdByPublicId(uuid)).thenReturn(Optional.of(userId));

        Long expectedUserId = service.getUserIdByPublicId(uuid);

        assertThat(expectedUserId).isEqualTo(userId);
    }

    @Test
    void getUserIdByPublicId_ShouldThrowExceptionWhenUserDoesNotExists() {
        UUID uuid = UUID.randomUUID();
        when(repository.findIdByPublicId(uuid)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUserIdByPublicId(uuid))
                .isInstanceOf(AppException.class);
    }

    @Test
    void isEmailUnique_ShouldPassWhenEmailIsUnique() {
        String email = "unique@mail.com";
        when(repository.findByEmail(email)).thenReturn(Optional.empty());

        assertThatCode(() -> service.isEmailUnique(email))
                .doesNotThrowAnyException();

        verify(repository, times(1)).findByEmail(email);
    }

    @Test
    void isEmailUnique_ShouldThrowExceptionWhenEmailAlreadyExists() {
        String email = "existing@mail.com";
        UserEntity existentUser = new UserEntity(
                1L, email, "nickname", "password", LocalDateTime.now(), UUID.randomUUID()
        );
        when(repository.findByEmail(email)).thenReturn(Optional.of(existentUser));

        assertThatThrownBy(() -> service.isEmailUnique(email))
                .isInstanceOf(AppException.class)
                .hasMessageContaining(email);

        verify(repository, times(1)).findByEmail(email);
    }

    @Test
    void isNicknameUnique_ShouldPassWhenNicknameIsUnique() {
        String nickname = "nickname";
        when(repository.findByNickname(nickname)).thenReturn(Optional.empty());

        assertThatCode(() -> service.isNicknameUnique(nickname))
                .doesNotThrowAnyException();

        verify(repository, times(1)).findByNickname(nickname);
    }

    @Test
    void isNicknameUnique_ShouldThrowExceptionWhenNicknameAlreadyExists() {
        String nickname = "existing nickname";
        UserEntity existentUser = new UserEntity(
                1L, "existing@mail.com", nickname, "password", LocalDateTime.now(), UUID.randomUUID()
        );
        when(repository.findByNickname(nickname)).thenReturn(Optional.of(existentUser));

        assertThatThrownBy(() -> service.isNicknameUnique(nickname))
                .isInstanceOf(AppException.class)
                .hasMessageContaining(nickname);

        verify(repository, times(1)).findByNickname(nickname);
    }
}
