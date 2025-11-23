package com.rufoof.models;

import java.time.LocalDateTime;

public class Fine {
    private int fineId;
    private int loanId;
    private int userId;
    private double amount;
    private String reason;
    private LocalDateTime issueDate;
    private LocalDateTime dueDate;
    private LocalDateTime paymentDate;
    private FineStatus status;

    // Enum
    public enum FineStatus {
        UNPAID, PAID, WAIVED
    }

    // Constructors
    public Fine() {
        this.issueDate = LocalDateTime.now();
        this.status = FineStatus.UNPAID;
    }

    public Fine(int loanId, int userId, double amount, String reason) {
        this();
        this.loanId = loanId;
        this.userId = userId;
        this.amount = amount;
        this.reason = reason;
    }

    // Getters and Setters
    public int getFineId() {
        return fineId;
    }

    public void setFineId(int fineId) {
        this.fineId = fineId;
    }

    public int getLoanId() {
        return loanId;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDateTime issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public FineStatus getStatus() {
        return status;
    }

    public void setStatus(FineStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Fine{" +
                "fineId=" + fineId +
                ", userId=" + userId +
                ", amount=" + amount +
                ", reason='" + reason + '\'' +
                ", status=" + status +
                '}';
    }
}