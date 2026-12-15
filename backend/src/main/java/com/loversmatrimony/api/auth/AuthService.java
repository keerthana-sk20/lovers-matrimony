package com.loversmatrimony.api.auth;

import com.loversmatrimony.api.common.ApiException;
import com.loversmatrimony.api.security.JwtService;
import com.loversmatrimony.api.user.User;
import com.loversmatrimony.api.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UserRepository users;
    private final VerificationTokenRepository tokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailDelivery emailDelivery;

    public AuthService(UserRepository users, VerificationTokenRepository tokens, PasswordEncoder passwordEncoder,
                       JwtService jwtService, EmailDelivery emailDelivery) {
        this.users = users;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailDelivery = emailDelivery;
    }

    public AuthDtos.MessageResponse register(AuthDtos.RegisterRequest request) {
        requireBcryptLength(request.password());
        if (!request.acceptedTerms()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You must accept the terms to register.");
        }
        if (Period.between(request.dateOfBirth(), LocalDate.now()).getYears() < 18) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You must be at least 18 years old to register.");
        }
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            return new AuthDtos.MessageResponse("If the address can be registered, a verification email will be sent.");
        }
        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setDateOfBirth(request.dateOfBirth());
        user.setGender(request.gender().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setLocation(request.location().trim());
        user.setProfilePictureUrl(request.profilePictureUrl());
        user.setRelationshipIntent(request.relationshipIntent().trim());
        user.setEmailVerified(false);
        users.save(user);
        issueToken(user, "Verify your Lovers Matrimony email", "/api/auth/verify?token=", "VERIFY");
        return new AuthDtos.MessageResponse("If the address can be registered, a verification email will be sent.");
    }

    public AuthDtos.MessageResponse verify(String rawToken) {
        VerificationToken token = tokens.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Verification link is invalid or expired."));
        if (!"VERIFY".equals(token.getPurpose()) || token.getExpiresAt().isBefore(Instant.now())) {
            tokens.delete(token);
            throw new ApiException(HttpStatus.BAD_REQUEST, "Verification link is invalid or expired.");
        }
        User user = users.findById(token.getUserId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Verification link is invalid or expired."));
        user.setEmailVerified(true);
        users.save(user);
        tokens.deleteByUserId(user.getId());
        return new AuthDtos.MessageResponse("Email verified. You can now log in.");
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        User user = users.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect."));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.");
        }
        if (!user.isEmailVerified()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Please verify your email before logging in.");
        }
        if (user.isSuspended()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This account is currently unavailable.");
        }
        return new AuthDtos.AuthResponse(jwtService.createToken(user), "Bearer",
                new AuthDtos.PublicUser(user.getId(), user.getFullName(), user.getEmail(), user.getRole()));
    }

    public AuthDtos.MessageResponse resendVerification(String email) {
        users.findByEmail(email.trim().toLowerCase())
                .filter(user -> !user.isEmailVerified())
                .ifPresent(user -> issueToken(user, "Verify your Lovers Matrimony email", "/api/auth/verify?token=", "VERIFY"));
        return new AuthDtos.MessageResponse("If the address has an unverified account, a verification email will be sent.");
    }

    public AuthDtos.MessageResponse requestPasswordReset(String email) {
        users.findByEmail(email.trim().toLowerCase())
                .filter(User::isEmailVerified)
                .ifPresent(user -> issueToken(user, "Reset your Lovers Matrimony password", "/reset-password?token=", "RESET"));
        return new AuthDtos.MessageResponse("If the address has a verified account, password reset instructions will be sent.");
    }

    public AuthDtos.MessageResponse resetPassword(AuthDtos.ResetPasswordRequest request) {
        requireBcryptLength(request.newPassword());
        VerificationToken token = tokens.findByTokenHash(hash(request.token()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Password reset link is invalid or expired."));
        if (!"RESET".equals(token.getPurpose()) || token.getExpiresAt().isBefore(Instant.now())) {
            tokens.delete(token);
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password reset link is invalid or expired.");
        }
        User user = users.findById(token.getUserId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Password reset link is invalid or expired."));
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        users.save(user);
        tokens.deleteByUserId(user.getId());
        return new AuthDtos.MessageResponse("Password updated. You can now log in.");
    }

    private void issueToken(User user, String subject, String path, String purpose) {
        tokens.deleteByUserId(user.getId());
        byte[] random = new byte[32];
        RANDOM.nextBytes(random);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
        tokens.save(new VerificationToken(hash(rawToken), user.getId(), purpose, Instant.now().plusSeconds(3600)));
        emailDelivery.send(user.getEmail(), subject, "Open this link within one hour: {{baseUrl}}" + path + rawToken);
    }

    private String hash(String value) {
        try {
            return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }

    private void requireBcryptLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must not exceed 72 UTF-8 bytes.");
        }
    }
}
