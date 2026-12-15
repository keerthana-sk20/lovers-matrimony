package com.loversmatrimony.api.connections;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("blocks")
@CompoundIndex(name = "block_pair_unique", def = "{'userId': 1, 'blockedUserId': 1}", unique = true)
public class Block {
    @Id
    private String id;
    private String userId;
    private String blockedUserId;

    public Block(String userId, String blockedUserId) {
        this.userId = userId;
        this.blockedUserId = blockedUserId;
    }
    public String getUserId() { return userId; }
    public String getBlockedUserId() { return blockedUserId; }
}
