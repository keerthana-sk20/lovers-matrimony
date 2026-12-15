package com.loversmatrimony.api.connections;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BlockRepository extends MongoRepository<Block, String> {
    boolean existsByUserIdAndBlockedUserId(String userId, String blockedUserId);
    Optional<Block> findByUserIdAndBlockedUserId(String userId, String blockedUserId);
    List<Block> findByUserIdOrBlockedUserId(String userId, String blockedUserId);
}
