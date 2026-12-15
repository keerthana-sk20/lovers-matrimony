package com.loversmatrimony.api.chat;

import com.loversmatrimony.api.common.ApiException;
import com.loversmatrimony.api.connections.ConnectionService;
import com.loversmatrimony.api.security.UserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches/{userId}/messages")
public class ChatController {
    public record SendMessageRequest(@NotBlank @Size(max = 2000) String body) {}

    private final ChatMessageRepository messages;
    private final ConnectionService connections;

    public ChatController(ChatMessageRepository messages, ConnectionService connections) {
        this.messages = messages;
        this.connections = connections;
    }

    @GetMapping
    List<ChatMessage> list(@AuthenticationPrincipal UserPrincipal principal, @PathVariable String userId) {
        String matchId = requireMatch(principal.id(), userId);
        return messages.findTop100ByMatchIdOrderBySentAtAsc(matchId);
    }

    @PostMapping
    ChatMessage send(@AuthenticationPrincipal UserPrincipal principal, @PathVariable String userId,
                     @Valid @RequestBody SendMessageRequest request) {
        String matchId = requireMatch(principal.id(), userId);
        return messages.save(new ChatMessage(matchId, principal.id(), request.body().trim()));
    }

    private String requireMatch(String firstId, String secondId) {
        if (firstId.equals(secondId)) throw new ApiException(HttpStatus.BAD_REQUEST, "A private chat requires another member.");
        connections.ensureNotBlocked(firstId, secondId);
        if (!connections.isMatched(firstId, secondId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Messaging is available only after mutual acceptance.");
        }
        return Stream.of(firstId, secondId).sorted().collect(java.util.stream.Collectors.joining(":"));
    }
}
