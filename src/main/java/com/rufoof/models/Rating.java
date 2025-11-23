package com.rufoof.models;

import java.time.LocalDateTime;

public class Rating {
    private int ratingId;
    private int loanId;
    private int raterId;
    private int ratedId;
    private int ratingValue;
    private String feedback;
    private LocalDateTime ratingDate;

    // Constructors
    public Rating() {
        this.ratingDate = LocalDateTime.now();
    }

    public Rating(int loanId, int raterId, int ratedId, int ratingValue) {
        this();
        this.loanId = loanId;
        this.raterId = raterId;
        this.ratedId = ratedId;
        this.ratingValue = ratingValue;
    }

    // Getters and Setters
    public int getRatingId() {
        return ratingId;
    }

    public void setRatingId(int ratingId) {
        this.ratingId = ratingId;
    }

    public int getLoanId() {
        return loanId;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public int getRaterId() {
        return raterId;
    }

    public void setRaterId(int raterId) {
        this.raterId = raterId;
    }

    public int getRatedId() {
        return ratedId;
    }

    public void setRatedId(int ratedId) {
        this.ratedId = ratedId;
    }

    public int getRatingValue() {
        return ratingValue;
    }

    public void setRatingValue(int ratingValue) {
        if (ratingValue >= 1 && ratingValue <= 5) {
            this.ratingValue = ratingValue;
        } else {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public LocalDateTime getRatingDate() {
        return ratingDate;
    }

    public void setRatingDate(LocalDateTime ratingDate) {
        this.ratingDate = ratingDate;
    }

    @Override
    public String toString() {
        return "Rating{" +
                "ratingId=" + ratingId +
                ", raterId=" + raterId +
                ", ratedId=" + ratedId +
                ", ratingValue=" + ratingValue +
                ", feedback='" + feedback + '\'' +
                '}';
    }
}