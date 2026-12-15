package com.loversmatrimony.api.connections;

import com.loversmatrimony.api.common.ApiException;
import com.loversmatrimony.api.security.UserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class SafetyController {
    public record ReportRequest(@NotBlank @Size(max = 500) String reason) {}
    public record MessageResponse(String message) {}
    private final BlockRepository blocks;
    private final ReportRepository reports;
    private final ConnectionService connections;

    public SafetyController(BlockRepository blocks, ReportRepository reports, ConnectionService connections) {
        this.blocks = blocks;
        this.reports = reports;
        this.connections = connections;
    }

    @PostMapping("/{userId}/block")
    @ResponseStatus(HttpStatus.CREATED)
    MessageResponse block(@AuthenticationPrincipal UserPrincipal principal, @PathVariable String userId) {
        if (principal.id().equals(userId)) throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot block yourself.");
        if (!blocks.existsByUserIdAndBlockedUserId(principal.id(), userId)) {
            blocks.save(new Block(principal.id(), userId));
        }
        return new MessageResponse("Profile blocked.");
    }

    @DeleteMapping("/{userId}/block")
    MessageResponse unblock(@AuthenticationPrincipal UserPrincipal principal, @PathVariable String userId) {
        blocks.findByUserIdAndBlockedUserId(principal.id(), userId).ifPresent(blocks::delete);
        return new MessageResponse("Profile unblocked.");
    }

    @PostMapping("/{userId}/report")
    @ResponseStatus(HttpStatus.ACCEPTED)
    MessageResponse report(@AuthenticationPrincipal UserPrincipal principal, @PathVariable String userId,
                           @Valid @RequestBody ReportRequest request) {
        if (principal.id().equals(userId)) throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot report your own profile.");
        reports.save(new Report(principal.id(), userId, request.reason().trim()));
        return new MessageResponse("Report submitted for review.");
    }
}
