package com.loversmatrimony.api.auth;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface VerificationTokenRepository extends MongoRepository<VerificationToken, String> {
    Optional<VerificationToken> findByTokenHash(String tokenHash);
    void deleteByUserId(String userId);
}
