package models;

import java.time.LocalDate;

public class Loan {
    private Book book;
    private User borrower;
    private User lender;
    private LocalDate requestDate;
    private LocalDate dueDate;
    private String status; // PENDING, ACTIVE, COMPLETED, REJECTED

    public Loan(Book book, User borrower, User lender) {
        this.book = book;
        this.borrower = borrower;
        this.lender = lender;
        this.requestDate = LocalDate.now();
        this.status = "PENDING";
    }

    public Book getBook() { return book; }
    public User getBorrower() { return borrower; }
    public User getLender() { return lender; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}
