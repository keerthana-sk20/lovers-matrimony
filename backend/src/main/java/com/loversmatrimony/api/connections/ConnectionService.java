package com.loversmatrimony.api.connections;

import com.loversmatrimony.api.common.ApiException;
import com.loversmatrimony.api.user.PublicProfile;
import com.loversmatrimony.api.user.User;
import com.loversmatrimony.api.user.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ConnectionService {
    private final ConnectionRepository connections;
    private final BlockRepository blocks;
    private final UserRepository users;

    public ConnectionService(ConnectionRepository connections, BlockRepository blocks, UserRepository users) {
        this.connections = connections;
        this.blocks = blocks;
        this.users = users;
    }

    public ConnectionDtos.RequestView sendInterest(String fromId, String toId) {
        if (fromId.equals(toId)) throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot connect with your own profile.");
        User recipient = findVisibleUser(toId);
        ensureNotBlocked(fromId, toId);
        if (connections.findByFromUserIdAndToUserId(fromId, toId).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "A connection request already exists.");
        }
        Connection connection = connections.save(new Connection(fromId, toId, "PENDING"));
        return new ConnectionDtos.RequestView(connection.getId(), connection.getStatus(), connection.getCreatedAt(),
                PublicProfile.from(recipient));
    }

    public List<ConnectionDtos.RequestView> requests(String userId) {
        return connections.findByToUserIdAndStatus(userId, "PENDING").stream()
                .map(connection -> new ConnectionDtos.RequestView(connection.getId(), connection.getStatus(),
                        connection.getCreatedAt(), users.findById(connection.getFromUserId())
                        .filter(User::isEmailVerified).map(PublicProfile::from).orElse(null)))
                .filter(request -> request.profile() != null)
                .toList();
    }

    public ConnectionDtos.DecisionResponse decide(String currentUserId, String connectionId, String decision) {
        Connection connection = connections.findById(connectionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Connection request not found."));
        if (!connection.getToUserId().equals(currentUserId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the recipient can respond to this request.");
        }
        if (!"PENDING".equals(connection.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "This request has already been answered.");
        }
        String normalized = decision.trim().toUpperCase();
        if (!normalized.equals("ACCEPT") && !normalized.equals("REJECT")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Decision must be ACCEPT or REJECT.");
        }
        ensureNotBlocked(currentUserId, connection.getFromUserId());
        connection.setStatus(normalized.equals("ACCEPT") ? "ACCEPTED" : "REJECTED");
        connections.save(connection);
        boolean matched = normalized.equals("ACCEPT")
                && connections.findByFromUserIdAndToUserId(currentUserId, connection.getFromUserId())
                .filter(reverse -> "ACCEPTED".equals(reverse.getStatus())).isPresent();
        return new ConnectionDtos.DecisionResponse(connection.getStatus(), matched);
    }

    public List<PublicProfile> matches(String currentUserId) {
        return connections.findByFromUserIdAndStatus(currentUserId, "ACCEPTED").stream()
                .filter(outgoing -> connections.findByFromUserIdAndToUserId(outgoing.getToUserId(), currentUserId)
                        .filter(reverse -> "ACCEPTED".equals(reverse.getStatus())).isPresent())
                .filter(outgoing -> !blocks.existsByUserIdAndBlockedUserId(currentUserId, outgoing.getToUserId())
                        && !blocks.existsByUserIdAndBlockedUserId(outgoing.getToUserId(), currentUserId))
                .map(Connection::getToUserId)
                .distinct()
                .map(users::findById)
                .flatMap(java.util.Optional::stream)
                .filter(User::isEmailVerified)
                .map(PublicProfile::from)
                .toList();
    }

    public boolean isMatched(String firstId, String secondId) {
        return connections.findByFromUserIdAndToUserId(firstId, secondId)
                .filter(outgoing -> "ACCEPTED".equals(outgoing.getStatus()))
                .isPresent()
                && connections.findByFromUserIdAndToUserId(secondId, firstId)
                .filter(reverse -> "ACCEPTED".equals(reverse.getStatus()))
                .isPresent();
    }

    public void ensureNotBlocked(String firstId, String secondId) {
        if (blocks.existsByUserIdAndBlockedUserId(firstId, secondId)
                || blocks.existsByUserIdAndBlockedUserId(secondId, firstId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This action is unavailable.");
        }
    }

    private User findVisibleUser(String id) {
        return users.findById(id).filter(User::isEmailVerified)
                .filter(user -> user.isProfileVisible() && !user.isSuspended())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Profile not found."));
    }
}
