package com.loversmatrimony.api.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Size(max = 100) String fullName,
            @NotNull LocalDate dateOfBirth,
            @NotBlank @Size(max = 40) String gender,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 12, max = 72) String password,
            @NotBlank @Size(max = 120) String location,
            @Size(max = 2048) @Pattern(regexp = "^https://\\S+$", message = "Profile picture URL must use HTTPS.") String profilePictureUrl,
            @NotBlank @Size(max = 120) String relationshipIntent,
            boolean acceptedTerms
    ) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record VerifyRequest(@NotBlank String token) {}
    public record AuthResponse(String accessToken, String tokenType, PublicUser user) {}
    public record PublicUser(String id, String fullName, String email, String role) {}
    public record MessageResponse(String message) {}
    public record ForgotPasswordRequest(@NotBlank @Email String email) {}
    public record ResetPasswordRequest(@NotBlank String token, @NotBlank @Size(min = 12, max = 72) String newPassword) {}
}
