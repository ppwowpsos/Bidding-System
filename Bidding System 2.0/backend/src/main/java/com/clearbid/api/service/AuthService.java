package com.clearbid.api.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clearbid.api.dto.AuthResponse;
import com.clearbid.api.dto.LoginRequest;
import com.clearbid.api.dto.RegisterRequest;
import com.clearbid.api.model.SessionToken;
import com.clearbid.api.model.User;
import com.clearbid.api.repository.SessionTokenRepository;
import com.clearbid.api.repository.UserRepository;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final SessionTokenRepository sessionTokenRepository;
    private final DtoMapper dtoMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${clearbid.session-hours:12}")
    private long sessionHours;

    public AuthService(UserRepository userRepository, SessionTokenRepository sessionTokenRepository, DtoMapper dtoMapper) {
        this.userRepository = userRepository;
        this.sessionTokenRepository = sessionTokenRepository;
        this.dtoMapper = dtoMapper;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already in use");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setCreatedAt(Instant.now());
        user.setProfilePicUrl(defaultProfilePicture(request.fullName()));
        userRepository.save(user);

        SessionToken session = createSession(user);
        return new AuthResponse(session.getToken(), dtoMapper.toUserDto(user));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        SessionToken session = createSession(user);
        return new AuthResponse(session.getToken(), dtoMapper.toUserDto(user));
    }

    @Transactional(readOnly = true)
    public User requireUserByToken(String token) {
        SessionToken session = sessionTokenRepository.findById(token)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session"));

        if (session.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Session expired");
        }

        return session.getUser();
    }

    @Transactional
    public void logout(String token) {
        sessionTokenRepository.deleteById(token);
    }

    @Transactional
    public void cleanupExpiredSessions() {
        sessionTokenRepository.deleteByExpiresAtBefore(Instant.now());
    }

    private SessionToken createSession(User user) {
        cleanupExpiredSessions();

        SessionToken session = new SessionToken();
        session.setToken(UUID.randomUUID().toString().replace("-", ""));
        session.setUser(user);
        session.setExpiresAt(Instant.now().plus(sessionHours, ChronoUnit.HOURS));
        return sessionTokenRepository.save(session);
    }

    private String defaultProfilePicture(String fullName) {
        String trimmedName = fullName == null ? "" : fullName.trim();
        String initial = trimmedName.isEmpty()
                ? "U"
                : trimmedName.substring(0, 1).toUpperCase(Locale.ROOT);
        String svg = """
                <svg xmlns='http://www.w3.org/2000/svg' width='240' height='240' viewBox='0 0 240 240'>
                    <rect width='240' height='240' rx='120' fill='#d7c4a4'/>
                    <text x='50%%' y='54%%' text-anchor='middle' dominant-baseline='middle'
                          font-family='Segoe UI, Arial, sans-serif' font-size='96' font-weight='700' fill='#6f4a1a'>%s</text>
                </svg>
                """.formatted(escapeSvg(initial));
        return "data:image/svg+xml;base64," + Base64.getEncoder().encodeToString(svg.getBytes(StandardCharsets.UTF_8));
    }

    private String escapeSvg(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
