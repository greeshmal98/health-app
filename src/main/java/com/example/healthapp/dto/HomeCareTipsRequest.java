package com.example.healthapp.dto;

import jakarta.validation.constraints.NotBlank;

public class HomeCareTipsRequest {


    @NotBlank
    private String issue;
    private String severity;
    private int durationHrs;


    public String getIssue() {
        return issue;
    }

    public void setIssue(String issue) {
        this.issue = issue;
    }

    public int getDurationHrs() {
        return durationHrs;
    }

    public void setDurationHrs(int durationHrs) {
        this.durationHrs = durationHrs;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }
}
