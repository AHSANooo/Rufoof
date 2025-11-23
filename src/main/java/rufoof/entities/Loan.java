// PATH: src/main/java/entities/Loan.java
package rufoof.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Loan is a borrowing transaction; id is UUID string.
 */
@Entity
@Table(name = "loans")
public class Loan {
    @Id private String id = UUID.randomUUID().toString();

    @ManyToOne private Book book;
    @ManyToOne private User borrower;
    @ManyToOne private User owner;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnedDate;
    private double fineAmount = 0.0;

    @Enumerated(EnumType.STRING) private Status status = Status.PENDING;

    public enum Status { PENDING, ACTIVE, COMPLETE, OVERDUE }

    public Loan(){}

    // getters/setters
    public String getId(){return id;}
    public Book getBook(){return book;}
    public void setBook(Book b){this.book=b;}
    public User getBorrower(){return borrower;}
    public void setBorrower(User u){this.borrower=u;}
    public User getOwner(){return owner;}
    public void setOwner(User u){this.owner=u;}
    public LocalDate getIssueDate(){return issueDate;}
    public void setIssueDate(LocalDate d){this.issueDate=d;}
    public LocalDate getDueDate(){return dueDate;}
    public void setDueDate(LocalDate d){this.dueDate=d;}
    public LocalDate getReturnedDate(){return returnedDate;}
    public void setReturnedDate(LocalDate d){this.returnedDate=d;}
    public double getFineAmount(){return fineAmount;}
    public void setFineAmount(double f){this.fineAmount=f;}
    public Status getStatus(){return status;}
    public void setStatus(Status s){this.status=s;}
}
