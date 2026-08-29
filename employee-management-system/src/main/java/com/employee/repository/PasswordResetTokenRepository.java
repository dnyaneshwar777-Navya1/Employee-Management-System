package com.employee.repository;

import java.util.Optional;
import com.employee.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import com.employee.entity.PasswordResetToken;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByToken(String token);
    Optional<PasswordResetToken> findByUser(User user);
}