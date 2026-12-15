package com.loversmatrimony.api.user;

import com.loversmatrimony.api.common.ApiException;
import com.loversmatrimony.api.security.UserPrincipal;
import com.loversmatrimony.api.connections.Block;
import com.loversmatrimony.api.connections.BlockRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/discovery")
public class DiscoveryController {
    private final MongoTemplate mongoTemplate;
    private final BlockRepository blocks;

    public DiscoveryController(MongoTemplate mongoTemplate, BlockRepository blocks) {
        this.mongoTemplate = mongoTemplate;
        this.blocks = blocks;
    }

    @GetMapping
    List<PublicProfile> discover(@AuthenticationPrincipal UserPrincipal principal,
                                 @RequestParam(defaultValue = "18") int minAge,
                                 @RequestParam(defaultValue = "100") int maxAge,
                                 @RequestParam(required = false) String gender,
                                 @RequestParam(required = false) String location,
                                 @RequestParam(required = false) String interest) {
        if (minAge < 18 || maxAge < minAge || maxAge > 120) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Age range must be valid and start at 18 or older.");
        }
        LocalDate today = LocalDate.now();
        Criteria criteria = Criteria.where("emailVerified").is(true)
                .and("suspended").is(false)
                .and("profileVisible").is(true)
                .and("dateOfBirth").gte(today.minusYears(maxAge + 1).plusDays(1))
                .lte(today.minusYears(minAge));
        if (gender != null && !gender.isBlank()) criteria.and("gender").is(gender.trim());
        if (location != null && !location.isBlank()) {
            criteria.and("location").regex(java.util.regex.Pattern.quote(location.trim()), "i");
        }
        if (interest != null && !interest.isBlank()) criteria.and("interests").is(interest.trim());
        Query query = new Query(criteria).limit(100);
        var blockedIds = principal == null ? java.util.Set.<String>of()
                : blocks.findByUserIdOrBlockedUserId(principal.id(), principal.id()).stream()
                .map(block -> block.getUserId().equals(principal.id()) ? block.getBlockedUserId() : block.getUserId())
                .collect(java.util.stream.Collectors.toSet());
        return mongoTemplate.find(query, User.class).stream()
                .filter(user -> (principal == null || !user.getId().equals(principal.id()))
                        && !blockedIds.contains(user.getId()))
                .map(PublicProfile::from)
                .toList();
    }
}
