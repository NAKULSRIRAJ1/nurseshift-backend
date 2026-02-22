package com.shiftassistant.shift_backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "shift_reports")
public class ShiftReport {

    @Id
    private String id;

    private String fromNurse;      // Nurse who submitted
    private String assignedTo;     // Nurse who receives shift
    private String summary;
    private String audioFilePath;
    private LocalDateTime submittedAt;

    // =====================
    // GETTERS AND SETTERS
    // =====================

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFromNurse() {
        return fromNurse;
    }

    public void setFromNurse(String fromNurse) {
        this.fromNurse = fromNurse;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getAudioFilePath() {
        return audioFilePath;
    }

    public void setAudioFilePath(String audioFilePath) {
        this.audioFilePath = audioFilePath;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}