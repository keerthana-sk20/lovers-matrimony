package com.loversmatrimony.api.connections;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("connections")
@CompoundIndex(name = "connection_pair_unique", def = "{'fromUserId': 1, 'toUserId': 1}", unique = true)
public class Connection {
    @Id
    private String id;
    private String fromUserId;
    private String toUserId;
    private String status;
    private Instant createdAt = Instant.now();

    public Connection(String fromUserId, String toUserId, String status) {
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.status = status;
    }

    public String getId() { return id; }
    public String getFromUserId() { return fromUserId; }
    public String getToUserId() { return toUserId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
