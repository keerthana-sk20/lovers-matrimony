package com.loversmatrimony.api.auth;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("verification_tokens")
public class VerificationToken {
    @Id
    private String id;
    @Indexed(unique = true)
    private String tokenHash;
    private String userId;
    private String purpose;
    private Instant expiresAt;

    public VerificationToken(String tokenHash, String userId, String purpose, Instant expiresAt) {
        this.tokenHash = tokenHash;
        this.userId = userId;
        this.purpose = purpose;
        this.expiresAt = expiresAt;
    }
    public String getTokenHash() { return tokenHash; }
    public String getUserId() { return userId; }
    public String getPurpose() { return purpose; }
    public Instant getExpiresAt() { return expiresAt; }
}
