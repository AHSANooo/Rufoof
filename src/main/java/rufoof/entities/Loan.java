// PATH: src/main/java/entities/Loan.java
package rufoof.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Loan is a borrowing transaction; id is UUID string.
 */
@Entity
@Table(name = "loans")
public class Loan {
    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrower_id")
    private User borrower;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnedDate;
    private double fineAmount = 0.0;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    public enum Status { PENDING, ACTIVE, COMPLETE, OVERDUE }

    public Loan() {}

    public Loan(Book book, User borrower, User owner) {
        this.book = book;
        this.borrower = borrower;
        this.owner = owner;
    }

    // --- getters / setters (preserve existing names) ---
    public String getId() { return id; }

    public Book getBook() { return book; }
    public void setBook(Book b) { this.book = b; }

    public User getBorrower() { return borrower; }
    public void setBorrower(User u) { this.borrower = u; }

    public User getOwner() { return owner; }
    public void setOwner(User u) { this.owner = u; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate d) { this.issueDate = d; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate d) { this.dueDate = d; }

    public LocalDate getReturnedDate() { return returnedDate; }
    public void setReturnedDate(LocalDate d) { this.returnedDate = d; }

    public double getFineAmount() { return fineAmount; }
    public void setFineAmount(double f) { this.fineAmount = f; }

    public Status getStatus() { return status; }
    public void setStatus(Status s) { this.status = s; }

    // --- convenience / compatibility helpers used by UI code ---

    /**
     * Alias used by some UI code that expects a `getLender()` method.
     */
    @Transient
    public User getLender() {
        return owner;
    }

    /**
     * Alias setter for lender/owner.
     */
    public void setLender(User lender) {
        this.owner = lender;
    }

    /**
     * Accept a string status (e.g. "COMPLETED", "COMPLETE", "ACTIVE") and map to the enum.
     * Accepts case-insensitive names and some common variants.
     */
    public void setStatus(String statusStr) {
        if (statusStr == null) return;
        String normalized = statusStr.trim().toUpperCase();
        switch (normalized) {
            case "COMPLETE":
            case "COMPLETED":
                this.status = Status.COMPLETE;
                break;
            case "ACTIVE":
                this.status = Status.ACTIVE;
                break;
            case "OVERDUE":
                this.status = Status.OVERDUE;
                break;
            default:
                this.status = Status.PENDING;
                break;
        }
    }

    /**
     * Return the status as string (null-safe).
     */
    @Transient
    public String getStatusString() {
        return status != null ? status.name() : null;
    }

    /**
     * Convenience to get lender name for UI rows.
     */
    @Transient
    public String getLenderName() {
        return owner != null ? owner.getName() : null;
    }

    /**
     * Convenience to get borrower email for UI filters.
     */
    @Transient
    public String getBorrowerEmail() {
        return borrower != null ? borrower.getEmail() : null;
    }

    // --- utility overrides ---
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Loan)) return false;
        Loan loan = (Loan) o;
        return Objects.equals(id, loan.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Loan{" +
                "id='" + id + '\'' +
                ", book=" + (book != null ? book.getTitle() : "null") +
                ", borrower=" + (borrower != null ? borrower.getEmail() : "null") +
                ", owner=" + (owner != null ? owner.getEmail() : "null") +
                ", issueDate=" + issueDate +
                ", dueDate=" + dueDate +
                ", returnedDate=" + returnedDate +
                ", fineAmount=" + fineAmount +
                ", status=" + status +
                '}';
    }
}
