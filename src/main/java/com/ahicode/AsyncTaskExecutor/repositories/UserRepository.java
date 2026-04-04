package com.ahicode.AsyncTaskExecutor.repositories;

import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity> findByNickname(String nickname);

    @Query("SELECT u.id FROM UserEntity u WHERE u.publicId = :publicId")
    Optional<Long> findIdByPublicId(UUID publicId);
}
