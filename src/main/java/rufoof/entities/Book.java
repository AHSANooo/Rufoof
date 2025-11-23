// PATH: src/main/java/entities/Book.java
package rufoof.entities;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Book entity storing optional metadata as fields.
 */
@Entity
@Table(name = "books")
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false) private String title;
    private String author;
    private String isbn;
    private String genre;
    private Integer yearPublished;
    private String conditionDesc;
    @ManyToOne private User owner;
    @Enumerated(EnumType.STRING) private BookStatus status = BookStatus.AVAILABLE;
    private Instant addedAt = Instant.now();
    private boolean removed = false;

    public enum BookStatus { AVAILABLE, ISSUED, RESERVED, REMOVED }

    public Book() {}
    public Book(String title, String author){ this.title=title; this.author=author; }

    // getters/setters
    public Long getId(){return id;}
    public String getTitle(){return title;}
    public void setTitle(String t){this.title=t;}
    public String getAuthor(){return author;}
    public void setAuthor(String a){this.author=a;}
    public User getOwner(){return owner;}
    public void setOwner(User o){this.owner=o;}
    public BookStatus getStatus(){return status;}
    public void setStatus(BookStatus s){this.status=s;}
    public boolean isRemoved(){return removed;}
    public void setRemoved(boolean r){this.removed=r;}
}
