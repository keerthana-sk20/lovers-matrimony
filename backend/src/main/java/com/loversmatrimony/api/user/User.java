package com.loversmatrimony.api.user;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("users")
public class User {
    @Id
    private String id;
    private String fullName;
    private LocalDate dateOfBirth;
    private String gender;
    @Indexed(unique = true)
    private String email;
    private String passwordHash;
    private String location;
    private String profilePictureUrl;
    private String bio = "";
    private List<String> interests = new ArrayList<>();
    private String relationshipIntent;
    private boolean profileVisible = true;
    private boolean emailVerified;
    private String role = "USER";
    private boolean suspended;
    private Instant createdAt = Instant.now();

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getProfilePictureUrl() { return profilePictureUrl; }
    public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests == null ? new ArrayList<>() : new ArrayList<>(interests); }
    public String getRelationshipIntent() { return relationshipIntent; }
    public void setRelationshipIntent(String relationshipIntent) { this.relationshipIntent = relationshipIntent; }
    public boolean isProfileVisible() { return profileVisible; }
    public void setProfileVisible(boolean profileVisible) { this.profileVisible = profileVisible; }
    public boolean isEmailVerified() { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isSuspended() { return suspended; }
    public void setSuspended(boolean suspended) { this.suspended = suspended; }
    public Instant getCreatedAt() { return createdAt; }
}
