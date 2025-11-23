package com.rufoof.models;

import java.time.LocalDateTime;

public class Loan {
    private int loanId;
    private int bookId;
    private int borrowerId;
    private int lenderId;
    private LocalDateTime loanDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
    private LoanStatus status;

    // Enum
    public enum LoanStatus {
        PENDING, APPROVED, ON_LOAN, RETURNED, REJECTED, OVERDUE
    }

    // Constructors
    public Loan() {
        this.loanDate = LocalDateTime.now();
        this.status = LoanStatus.PENDING;
    }

    public Loan(int bookId, int borrowerId, int lenderId, LocalDateTime dueDate) {
        this();
        this.bookId = bookId;
        this.borrowerId = borrowerId;
        this.lenderId = lenderId;
        this.dueDate = dueDate;
    }

    // Getters and Setters
    public int getLoanId() {
        return loanId;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getBorrowerId() {
        return borrowerId;
    }

    public void setBorrowerId(int borrowerId) {
        this.borrowerId = borrowerId;
    }

    public int getLenderId() {
        return lenderId;
    }

    public void setLenderId(int lenderId) {
        this.lenderId = lenderId;
    }

    public LocalDateTime getLoanDate() {
        return loanDate;
    }

    public void setLoanDate(LocalDateTime loanDate) {
        this.loanDate = loanDate;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Loan{" +
                "loanId=" + loanId +
                ", bookId=" + bookId +
                ", borrowerId=" + borrowerId +
                ", lenderId=" + lenderId +
                ", status=" + status +
                ", dueDate=" + dueDate +
                '}';
    }

    // Check if loan is overdue
    public boolean isOverdue() {
        if (status == LoanStatus.ON_LOAN && dueDate != null) {
            return LocalDateTime.now().isAfter(dueDate);
        }
        return false;
    }

    // Calculate days overdue
    public long getDaysOverdue() {
        if (isOverdue()) {
            return java.time.Duration.between(dueDate, LocalDateTime.now()).toDays();
        }
        return 0;
    }

    // Calculate fine amount (Rs. 100 per day)
    public double calculateFine() {
        return getDaysOverdue() * 100.0;
    }

}