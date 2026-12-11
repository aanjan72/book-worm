package com.bookworm.user.repository;

import com.bookworm.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Optional<User> findByPhoneNumber(String phoneNumber);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    @Query("SELECT u FROM User u WHERE u.id = :id AND u.deletedAt IS NULL AND u.active = true")
    Optional<User> findActiveById(UUID id);

    @Query("SELECT u FROM User u WHERE (u.email = :identifier OR u.phoneNumber = :identifier) AND u.deletedAt IS NULL")
    Optional<User> findByEmailOrPhone(String identifier);
}
