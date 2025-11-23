package com.rufoof.models;

import java.time.LocalDateTime;

public class Suggestion {
    private int suggestionId;
    private int userId;
    private String title;
    private String description;
    private SuggestionStatus status;
    private LocalDateTime submittedDate;

    // Enum
    public enum SuggestionStatus {
        SUBMITTED, REVIEWED, IMPLEMENTED, REJECTED
    }

    // Constructors
    public Suggestion() {
        this.status = SuggestionStatus.SUBMITTED;
        this.submittedDate = LocalDateTime.now();
    }

    public Suggestion(int userId, String title, String description) {
        this();
        this.userId = userId;
        this.title = title;
        this.description = description;
    }

    // Getters and Setters
    public int getSuggestionId() {
        return suggestionId;
    }

    public void setSuggestionId(int suggestionId) {
        this.suggestionId = suggestionId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public SuggestionStatus getStatus() {
        return status;
    }

    public void setStatus(SuggestionStatus status) {
        this.status = status;
    }

    public LocalDateTime getSubmittedDate() {
        return submittedDate;
    }

    public void setSubmittedDate(LocalDateTime submittedDate) {
        this.submittedDate = submittedDate;
    }

    @Override
    public String toString() {
        return "Suggestion{" +
                "suggestionId=" + suggestionId +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", submittedDate=" + submittedDate +
                '}';
    }
}