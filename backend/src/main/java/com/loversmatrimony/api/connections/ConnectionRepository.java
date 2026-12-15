package com.loversmatrimony.api.connections;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ConnectionRepository extends MongoRepository<Connection, String> {
    Optional<Connection> findByFromUserIdAndToUserId(String fromUserId, String toUserId);
    List<Connection> findByToUserIdAndStatus(String toUserId, String status);
    List<Connection> findByFromUserIdAndStatus(String fromUserId, String status);
}
