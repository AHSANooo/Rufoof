// PATH: src/main/java/repositories/BookRepository.java
package rufoof.repositories;
import rufoof.entities.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByTitleContainingIgnoreCase(String q);
    List<Book> findByOwnerId(Long ownerId);

    // Added: used by BookService.search(...)
    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author);

    // Added: used by BookService.findByTitle(...)
    Optional<Book> findByTitle(String title);

}
