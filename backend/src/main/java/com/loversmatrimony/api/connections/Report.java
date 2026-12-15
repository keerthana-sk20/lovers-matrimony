package com.loversmatrimony.api.connections;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("reports")
public class Report {
    @Id
    private String id;
    private String reporterId;
    private String reportedUserId;
    private String reason;
    private String status = "OPEN";
    private Instant createdAt = Instant.now();

    public Report(String reporterId, String reportedUserId, String reason) {
        this.reporterId = reporterId;
        this.reportedUserId = reportedUserId;
        this.reason = reason;
    }
    public String getId() { return id; }
    public String getReporterId() { return reporterId; }
    public String getReportedUserId() { return reportedUserId; }
    public String getReason() { return reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
