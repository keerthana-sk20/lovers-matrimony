package com.loversmatrimony.api.connections;

import com.loversmatrimony.api.user.PublicProfile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class ConnectionDtos {
    private ConnectionDtos() {}
    public record DecisionRequest(@NotBlank String decision) {}
    public record RequestView(String id, String status, Instant createdAt, PublicProfile profile) {}
    public record DecisionResponse(String status, boolean matched) {}
}
