package com.loversmatrimony.api.connections;

import com.loversmatrimony.api.security.UserPrincipal;
import com.loversmatrimony.api.user.PublicProfile;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ConnectionController {
    private final ConnectionService service;

    public ConnectionController(ConnectionService service) {
        this.service = service;
    }

    @PostMapping("/connections/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    ConnectionDtos.RequestView sendInterest(@AuthenticationPrincipal UserPrincipal principal, @PathVariable String userId) {
        return service.sendInterest(principal.id(), userId);
    }

    @GetMapping("/connections/requests")
    List<ConnectionDtos.RequestView> requests(@AuthenticationPrincipal UserPrincipal principal) {
        return service.requests(principal.id());
    }

    @PatchMapping("/connections/{connectionId}")
    ConnectionDtos.DecisionResponse decide(@AuthenticationPrincipal UserPrincipal principal,
                                           @PathVariable String connectionId,
                                           @Valid @RequestBody ConnectionDtos.DecisionRequest request) {
        return service.decide(principal.id(), connectionId, request.decision());
    }

    @GetMapping("/matches")
    List<PublicProfile> matches(@AuthenticationPrincipal UserPrincipal principal) {
        return service.matches(principal.id());
    }
}
