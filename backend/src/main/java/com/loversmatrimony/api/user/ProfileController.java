package com.loversmatrimony.api.user;

import com.loversmatrimony.api.common.ApiException;
import com.loversmatrimony.api.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
public class ProfileController {
    private final UserRepository users;

    public ProfileController(UserRepository users) {
        this.users = users;
    }

    @GetMapping
    ProfileDtos.OwnProfile getOwnProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return ProfileDtos.OwnProfile.from(findUser(principal.id()));
    }

    @PutMapping
    ProfileDtos.OwnProfile updateProfile(@AuthenticationPrincipal UserPrincipal principal,
                                         @Valid @RequestBody ProfileDtos.UpdateRequest request) {
        User user = findUser(principal.id());
        user.setLocation(request.location().trim());
        user.setProfilePictureUrl(request.profilePictureUrl());
        user.setBio(request.bio() == null ? "" : request.bio().trim());
        user.setInterests(request.interests());
        user.setRelationshipIntent(request.relationshipIntent().trim());
        user.setProfileVisible(request.profileVisible());
        return ProfileDtos.OwnProfile.from(users.save(user));
    }

    private User findUser(String id) {
        return users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found."));
    }
}
