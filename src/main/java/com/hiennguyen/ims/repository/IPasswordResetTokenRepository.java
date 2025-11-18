package com.hiennguyen.ims.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hiennguyen.ims.entities.PasswordResetToken;

public interface IPasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {
    Optional<PasswordResetToken> findByHashedTokenId(String hashedTokenId);

    Optional<PasswordResetToken> findByEmail(String email);

    void deleteByHashedTokenId(String hashedTokenId);
}