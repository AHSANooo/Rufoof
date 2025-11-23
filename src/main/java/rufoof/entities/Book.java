package rufoof.entities;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

/**
 * Book entity storing optional metadata as fields.
 */
@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String author;
    private String isbn;
    private String genre;
    private Integer yearPublished;
    private String conditionDesc;

    @Column(name = "is_available_for_loan")
    private Boolean isAvailableForLoan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @Enumerated(EnumType.STRING)
    private BookStatus status = BookStatus.AVAILABLE;

    private Instant addedAt = Instant.now();
    private boolean removed = false;

    public enum BookStatus { AVAILABLE, ISSUED, RESERVED, REMOVED }

    public Book() {}

    public Book(String title, String author) {
        this.title = title;
        this.author = author;
    }

    // getters / setters
    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String t) { this.title = t; }

    public String getAuthor() { return author; }
    public void setAuthor(String a) { this.author = a; }

    public String getISBN() { return isbn; }
    public void setISBN(String isbn) { this.isbn = isbn; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public Integer getYearPublished() { return yearPublished; }
    public void setYearPublished(Integer yearPublished) { this.yearPublished = yearPublished; }

    public String getConditionDesc() { return conditionDesc; }
    public void setConditionDesc(String conditionDesc) { this.conditionDesc = conditionDesc; }

    public Boolean getIsAvailableForLoan() { return isAvailableForLoan; }
    public void setIsAvailableForLoan(Boolean available) { this.isAvailableForLoan = available; }

    public User getOwner() { return owner; }
    public void setOwner(User o) { this.owner = o; }

    public BookStatus getStatus() { return status; }
    public void setStatus(BookStatus s) { this.status = s; }

    public Instant getAddedAt() { return addedAt; }
    public void setAddedAt(Instant addedAt) { this.addedAt = addedAt; }

    public boolean isRemoved() { return removed; }
    public void setRemoved(boolean r) { this.removed = r; }

    public String getOwnerEmail() { return owner != null ? owner.getEmail() : null; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        Book book = (Book) o;
        return Objects.equals(id, book.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
