package com.ahicode.AsyncTaskExecutor.slice.repository;

import com.ahicode.AsyncTaskExecutor.config.TestCacheConfiguration;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import com.ahicode.AsyncTaskExecutor.config.TestContainerConfiguration;
import com.ahicode.AsyncTaskExecutor.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({TestContainerConfiguration.class, TestCacheConfiguration.class})
public class UserRepositoryTest {

    private UserEntity user;

    @Autowired
    private UserRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setup() {
        String email = "test@mail.com";
        String nickname = "testNickname";
        String password = "password";
        LocalDateTime createAt = LocalDateTime.of(2005, 5, 5, 5, 5);
        UUID uuid = UUID.randomUUID();

        user = new UserEntity(
                null, email, nickname, password, createAt, uuid
        );
    }

    @Test
    void findByEmail_ShouldReturnUser_WhenEmailExists() {
        UserEntity savedEntity = entityManager.persistAndFlush(user);
        entityManager.clear();

        Optional<UserEntity> found = repository.findByEmail("test@mail.com");

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(savedEntity.getId());
        assertThat(found.get().getEmail()).isEqualTo(savedEntity.getEmail());
        assertThat(found.get().getNickname()).isEqualTo(savedEntity.getNickname());
        assertThat(found.get().getPassword()).isEqualTo(savedEntity.getPassword());
        assertThat(found.get().getCreateAt()).isEqualTo(savedEntity.getCreateAt());
    }

    @Test
    void findByEmail_ShouldReturnEmpty_WhenEmailDoesNotExists() {
        Optional<UserEntity> found = repository.findByEmail("nonexistent@mail.com");

        assertThat(found).isEmpty();
    }

    @Test
    void findByNickname_ShouldReturnUser_WhenNicknameExists() {
        UserEntity savedEntity = entityManager.persistAndFlush(user);
        entityManager.clear();

        Optional<UserEntity> found = repository.findByNickname("testNickname");

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(savedEntity.getId());
        assertThat(found.get().getEmail()).isEqualTo(savedEntity.getEmail());
        assertThat(found.get().getNickname()).isEqualTo(savedEntity.getNickname());
        assertThat(found.get().getPassword()).isEqualTo(savedEntity.getPassword());
        assertThat(found.get().getCreateAt()).isEqualTo(savedEntity.getCreateAt());
    }

    @Test
    void findByNickname_ShouldReturnEmpty_WhenNicknameDoesNotExists() {
        Optional<UserEntity> found = repository.findByNickname("nickname");

        assertThat(found).isEmpty();
    }
}
