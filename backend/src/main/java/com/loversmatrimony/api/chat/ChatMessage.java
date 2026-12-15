package com.loversmatrimony.api.chat;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("messages")
public class ChatMessage {
    @Id
    private String id;
    @Indexed
    private String matchId;
    private String senderId;
    private String body;
    private Instant sentAt = Instant.now();

    public ChatMessage(String matchId, String senderId, String body) {
        this.matchId = matchId;
        this.senderId = senderId;
        this.body = body;
    }
    public String getId() { return id; }
    public String getMatchId() { return matchId; }
    public String getSenderId() { return senderId; }
    public String getBody() { return body; }
    public Instant getSentAt() { return sentAt; }
}
