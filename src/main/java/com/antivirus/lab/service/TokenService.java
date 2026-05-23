package com.antivirus.lab.service;

import com.antivirus.lab.model.SessionStatus;
import com.antivirus.lab.model.User;
import com.antivirus.lab.model.UserSession;
import com.antivirus.lab.repository.UserSessionRepository;
import com.antivirus.lab.security.JwtTokenProvider;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TokenService {

    private final UserSessionRepository sessionRepository;
    private final JwtTokenProvider tokenProvider;

    public TokenService(UserSessionRepository sessionRepository, JwtTokenProvider tokenProvider) {
        this.sessionRepository = sessionRepository;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public TokenPair createTokenPair(UserDetails userDetails, User user) {
        // Сначала создаём сессию с временным refresh-токеном (без sessionId)
        String tempRefreshToken = tokenProvider.generateRefreshToken(userDetails, null);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusSeconds(tokenProvider.getRefreshExpirationMs() / 1000);

        UserSession session = new UserSession(user, tempRefreshToken, now, expiresAt);
        session = sessionRepository.save(session);

        // Генерируем финальный refresh-токен с реальным sessionId
        String refreshToken = tokenProvider.generateRefreshToken(userDetails, session.getId());
        session.setRefreshToken(refreshToken);
        sessionRepository.save(session);

        String accessToken = tokenProvider.generateAccessToken(userDetails, user.getId(), user.getRole().name());

        return new TokenPair(accessToken, refreshToken);
    }

    @Transactional
    public TokenPair refreshTokens(String refreshToken) {
        // 1. Проверить валидность refresh-токена
        if (!tokenProvider.validateRefreshToken(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        // 2. Найти сессию по токену
        UserSession session = sessionRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        // 3. Проверить статус сессии
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new RuntimeException("Session is not active");
        }

        // 4. Проверить срок действия сессии
        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            session.setStatus(SessionStatus.EXPIRED);
            sessionRepository.save(session);
            throw new RuntimeException("Refresh token expired");
        }

        User user = session.getUser();
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(user.getRole().name())
                .build();

        // 5. Отозвать старую сессию
        session.setStatus(SessionStatus.REVOKED);
        sessionRepository.save(session);

        // 6. Создать новую пару токенов
        return createTokenPair(userDetails, user);
    }

    @Transactional
    public void revokeSession(String refreshToken) {
        sessionRepository.findByRefreshToken(refreshToken)
                .ifPresent(session -> {
                    session.setStatus(SessionStatus.REVOKED);
                    sessionRepository.save(session);
                });
    }

    public static class TokenPair {
        private final String accessToken;
        private final String refreshToken;

        public TokenPair(String accessToken, String refreshToken) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }

        public String getAccessToken() { return accessToken; }
        public String getRefreshToken() { return refreshToken; }
    }
}