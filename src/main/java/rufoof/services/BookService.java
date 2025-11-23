// PATH: src/main/java/services/BookService.java
package rufoof.services;

import rufoof.entities.Book;
import rufoof.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rufoof.repositories.BookRepository;
import rufoof.repositories.UserRepository;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * BookService: create, search, logical remove, list by owner
 */

@Service
@Transactional
public class BookService {
    @Autowired private BookRepository bookRepo;
    @Autowired private UserRepository userRepo;

    public Book createBook(String title, String author, Long ownerId) {
        Book b = new Book(title, author);
        if (ownerId != null) userRepo.findById(ownerId).ifPresent(b::setOwner);
        return bookRepo.save(b);
    }

    public List<Book> searchByTitle(String q) {
        if (q == null || q.isBlank()) return bookRepo.findAll();
        return bookRepo.findByTitleContainingIgnoreCase(q);
    }

    public List<Book> findByOwnerId(Long ownerId) { return bookRepo.findByOwnerId(ownerId); }
    public Optional<Book> findById(Long id) { return bookRepo.findById(id); }

    public void removeBook(Long bookId, Long actorUserId, String reason) {
        bookRepo.findById(bookId).ifPresent(b -> {
            if (b.getStatus() == Book.BookStatus.ISSUED) throw new RuntimeException("Book issued; cannot remove.");
            b.setRemoved(true);
            b.setStatus(Book.BookStatus.REMOVED);
            bookRepo.save(b);
            System.out.println("Book " + bookId + " removed by " + actorUserId + ": " + reason);
        });
    }

    public List<Book> search(String q) {
        String query = (q == null) ? "" : q.trim();
        if (query.isEmpty()) {
            return bookRepo.findAll();
        }
        return bookRepo.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
    }

    public Optional<Book> findByTitle(String title) {
        return bookRepo.findByTitle(title);
    }

    public Book save(Book book) {
        return bookRepo.save(book);
    }

}
