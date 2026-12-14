package com.example.project_2application;

import com.google.firebase.Timestamp;

public class Report {
    private String id;
    private String reporterId;
    private String reason;
    private String details;
    private Timestamp timestamp;

    public Report() {
        // Required for Firebase
    }

    public Report(String id, String reporterId, String reason, String details, Timestamp timestamp) {
        this.id = id;
        this.reporterId = reporterId;
        this.reason = reason;
        this.details = details;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getReporterId() { return reporterId; }
    public void setReporterId(String reporterId) { this.reporterId = reporterId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
}
