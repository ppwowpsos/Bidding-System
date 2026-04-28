package com.clearbid.api.repository;

import com.clearbid.api.model.SessionToken;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface SessionTokenRepository extends JpaRepository<SessionToken, String> {
    @Override
    @EntityGraph(attributePaths = "user")
    Optional<SessionToken> findById(String token);

    void deleteByExpiresAtBefore(Instant time);
}
