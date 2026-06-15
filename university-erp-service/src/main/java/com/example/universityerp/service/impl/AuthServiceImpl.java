package com.example.universityerp.service.impl;

import com.example.universityerp.config.ApplicationSecurityProperties;
import com.example.universityerp.domain.RefreshToken;
import com.example.universityerp.domain.Student;
import com.example.universityerp.dto.auth.LoginRequest;
import com.example.universityerp.dto.auth.LoginResponse;
import com.example.universityerp.dto.auth.RefreshTokenRequest;
import com.example.universityerp.exception.AccountLockedException;
import com.example.universityerp.exception.AuthenticationFailedException;
import com.example.universityerp.exception.InvalidRefreshTokenException;
import com.example.universityerp.repository.RefreshTokenRepository;
import com.example.universityerp.repository.StudentRepository;
import com.example.universityerp.security.JwtService;
import com.example.universityerp.service.AuthService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final String GENERIC_AUTH_ERROR = "Invalid credentials";

    private final StudentRepository studentRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ApplicationSecurityProperties properties;

    public AuthServiceImpl(
            StudentRepository studentRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            ApplicationSecurityProperties properties
    ) {
        this.studentRepository = studentRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.properties = properties;
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        Student student = studentRepository.findByRegistration(request.registration()).orElse(null);
        if (student == null) {
            log.warn("event=auth_failed registration={} reason=generic_failure", request.registration());
            throw new AuthenticationFailedException(GENERIC_AUTH_ERROR);
        }

        validateLock(student);

        if (!passwordEncoder.matches(request.password(), student.getPasswordHash())) {
            student.registerFailure(properties.lock().maxAttempts(), Instant.now());
            studentRepository.save(student);
            log.warn("event=auth_failed registration={} reason=generic_failure attempts={}",
                    request.registration(), student.getFailedAttempts());
            if (!student.isAccountNonLocked()) {
                throw new AccountLockedException("Account locked for 15 minutes due to repeated failures");
            }
            throw new AuthenticationFailedException(GENERIC_AUTH_ERROR);
        }

        student.resetFailures();
        studentRepository.save(student);
        log.info("event=auth_succeeded registration={}", student.getRegistration());
        return issueTokens(student);
    }

    @Override
    @Transactional
    public LoginResponse refresh(RefreshTokenRequest request) {
        RefreshToken persistedToken = refreshTokenRepository.findByTokenHash(hashToken(request.refreshToken()))
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token is invalid"));

        if (persistedToken.isRevoked() || persistedToken.isExpired(Instant.now())) {
            throw new InvalidRefreshTokenException("Refresh token is expired or revoked");
        }

        persistedToken.revoke();
        refreshTokenRepository.save(persistedToken);
        log.info("event=refresh_rotated registration={}", persistedToken.getStudent().getRegistration());
        return issueTokens(persistedToken.getStudent());
    }

    private void validateLock(Student student) {
        if (!student.isAccountNonLocked()) {
            Instant lockedUntil = student.getLockTime().plusSeconds(properties.lock().durationMinutes() * 60);
            if (lockedUntil.isAfter(Instant.now())) {
                log.warn("event=auth_blocked registration={} reason=account_locked", student.getRegistration());
                throw new AccountLockedException("Account locked for 15 minutes due to repeated failures");
            }

            student.unlock();
            studentRepository.save(student);
        }
    }

    private LoginResponse issueTokens(Student student) {
        String accessToken = jwtService.generateAccessToken(student.getRegistration());
        String rawRefreshToken = UUID.randomUUID() + "." + UUID.randomUUID();
        RefreshToken refreshToken = new RefreshToken(
                UUID.randomUUID(),
                hashToken(rawRefreshToken),
                student,
                Instant.now().plusSeconds(properties.refreshToken().expirationSeconds()),
                false
        );
        refreshTokenRepository.save(refreshToken);
        return new LoginResponse(accessToken, jwtService.accessTokenExpirySeconds(), rawRefreshToken);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm should always be available", exception);
        }
    }
}
