package com.loversmatrimony.api.admin;

import com.loversmatrimony.api.common.ApiException;
import com.loversmatrimony.api.connections.Report;
import com.loversmatrimony.api.connections.ReportRepository;
import com.loversmatrimony.api.user.User;
import com.loversmatrimony.api.user.UserRepository;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final UserRepository users;
    private final ReportRepository reports;

    public AdminController(UserRepository users, ReportRepository reports) {
        this.users = users;
        this.reports = reports;
    }

    @GetMapping("/users")
    List<AdminUser> users(@RequestParam(defaultValue = "100") int limit) {
        if (limit < 1 || limit > 500) throw new ApiException(HttpStatus.BAD_REQUEST, "Limit must be between 1 and 500.");
        return users.findAll(PageRequest.of(0, limit)).map(AdminUser::from).getContent();
    }

    @GetMapping("/reports")
    List<Report> reports(@RequestParam(defaultValue = "OPEN") String status) {
        return reports.findByStatusOrderByCreatedAtAsc(status.toUpperCase());
    }

    @PatchMapping("/users/{userId}/suspension")
    AdminUser suspend(@PathVariable String userId, @RequestBody Map<String, Boolean> request) {
        Boolean suspended = request.get("suspended");
        if (suspended == null) throw new ApiException(HttpStatus.BAD_REQUEST, "A suspended boolean is required.");
        User user = users.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found."));
        user.setSuspended(suspended);
        return AdminUser.from(users.save(user));
    }

    @PatchMapping("/reports/{reportId}")
    Report resolveReport(@PathVariable String reportId, @RequestBody Map<String, String> request) {
        String status = request.get("status");
        if (status == null || !List.of("REVIEWED", "DISMISSED").contains(status)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Status must be REVIEWED or DISMISSED.");
        }
        Report report = reports.findById(reportId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Report not found."));
        report.setStatus(status);
        return reports.save(report);
    }

    public record AdminUser(String id, String fullName, String email, boolean emailVerified,
                            boolean profileVisible, boolean suspended, String role, java.time.Instant createdAt) {
        static AdminUser from(User user) {
            return new AdminUser(user.getId(), user.getFullName(), user.getEmail(), user.isEmailVerified(),
                    user.isProfileVisible(), user.isSuspended(), user.getRole(), user.getCreatedAt());
        }
    }
}
