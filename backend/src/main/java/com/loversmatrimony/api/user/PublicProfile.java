package com.loversmatrimony.api.user;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public record PublicProfile(
        String id,
        String fullName,
        int age,
        String gender,
        String location,
        String profilePictureUrl,
        String bio,
        List<String> interests,
        String relationshipIntent
) {
    public static PublicProfile from(User user) {
        return new PublicProfile(
                user.getId(),
                user.getFullName(),
                Period.between(user.getDateOfBirth(), LocalDate.now()).getYears(),
                user.getGender(),
                user.getLocation(),
                user.getProfilePictureUrl(),
                user.getBio(),
                user.getInterests() == null ? List.of() : List.copyOf(user.getInterests()),
                user.getRelationshipIntent()
        );
    }
}
