package com.example.healthapp.dto;

import java.util.List;

public class HomeCareTipsResponse {

    private String severity;
    private List<String> hometips;
    private String warning;
    private String escalationRequired;

    public HomeCareTipsResponse() {
    }

    public HomeCareTipsResponse(String severity, List<String> hometips, String warning, String escalationRequired) {
        this.severity = severity;
        this.hometips = hometips;
        this.warning = warning;
        this.escalationRequired = escalationRequired;
    }

    public String getSeverity() {
        return severity;
    }

    public List<String> getHometips() {
        return hometips;
    }

    public String getWarning() {
        return warning;
    }

    public String getEscalationRequired() {
        return escalationRequired;
    }
}
