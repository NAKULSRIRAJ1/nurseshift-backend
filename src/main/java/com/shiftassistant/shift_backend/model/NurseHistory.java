package com.shiftassistant.shift_backend.model;

import java.time.LocalDateTime;

public class NurseHistory {

    private String nurseUsername;
    private String action; // ASSIGNED, HANDOFF
    private LocalDateTime timestamp;

    public NurseHistory() {}

    public NurseHistory(String nurseUsername, String action) {
        this.nurseUsername = nurseUsername;
        this.action = action;
        this.timestamp = LocalDateTime.now();
    }

    public String getNurseUsername() {
        return nurseUsername;
    }

    public void setNurseUsername(String nurseUsername) {
        this.nurseUsername = nurseUsername;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}