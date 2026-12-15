package com.loversmatrimony.api.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public final class ProfileDtos {
    private ProfileDtos() {}

    public record UpdateRequest(
            @NotBlank @Size(max = 120) String location,
            @Size(max = 2048) @Pattern(regexp = "^(https://\\S+|http://localhost(:\\d+)?/uploads/\\S+)$", message = "Profile picture URL must use HTTPS.") String profilePictureUrl,
            @Size(max = 500) String bio,
            @Size(max = 30) List<@Size(max = 40) String> interests,
            @NotBlank @Size(max = 120) String relationshipIntent,
            boolean profileVisible
    ) {}

    public record OwnProfile(
            String id, String fullName, java.time.LocalDate dateOfBirth, String gender, String email,
            String location, String profilePictureUrl, String bio, List<String> interests,
            String relationshipIntent, boolean profileVisible, boolean emailVerified
    ) {
        public static OwnProfile from(User user) {
            return new OwnProfile(user.getId(), user.getFullName(), user.getDateOfBirth(), user.getGender(),
                    user.getEmail(), user.getLocation(), user.getProfilePictureUrl(), user.getBio(),
                    List.copyOf(user.getInterests()), user.getRelationshipIntent(), user.isProfileVisible(),
                    user.isEmailVerified());
        }
    }
}
