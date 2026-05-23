package com.antivirus.lab.repository;

import com.antivirus.lab.model.SessionStatus;
import com.antivirus.lab.model.User;
import com.antivirus.lab.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findByRefreshToken(String refreshToken);
    List<UserSession> findAllByUserAndStatus(User user, SessionStatus status);
    void deleteByExpiresAtBefore(LocalDateTime now);
}