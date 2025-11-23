package rufoof.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rufoof.entities.Book;
import rufoof.services.BookService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {

    @Autowired
    private BookService bookService;

    @GetMapping("/search")
    public ResponseEntity<?> searchBooks(@RequestParam(required = false, defaultValue = "") String query) {
        List<Book> books = bookService.searchByTitle(query);
        List<Map<String, Object>> result = books.stream()
                .filter(b -> !b.isRemoved())
                .map(this::bookToMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/owned/{ownerId}")
    public ResponseEntity<?> getOwnedBooks(@PathVariable Long ownerId) {
        List<Book> books = bookService.findByOwnerId(ownerId);
        List<Map<String, Object>> result = books.stream()
                .filter(b -> !b.isRemoved())
                .map(this::bookToMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<?> createBook(@RequestBody Map<String, Object> payload) {
        try {
            String title = (String) payload.get("title");
            String author = (String) payload.get("author");
            Long ownerId = payload.get("ownerId") != null ?
                    Long.parseLong(payload.get("ownerId").toString()) : null;

            Book book = bookService.createBook(title, author, ownerId);
            return ResponseEntity.ok(bookToMap(book));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<?> removeBook(
            @PathVariable Long bookId,
            @RequestParam Long actorUserId,
            @RequestParam(required = false, defaultValue = "User requested removal") String reason) {
        try {
            bookService.removeBook(bookId, actorUserId, reason);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    private Map<String, Object> bookToMap(Book book) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", book.getId());
        map.put("title", book.getTitle());
        map.put("author", book.getAuthor());
        map.put("status", book.getStatus().toString());
        map.put("available", book.getStatus() == Book.BookStatus.AVAILABLE);
        map.put("ownerEmail", book.getOwner() != null ? book.getOwner().getEmail() : null);
        map.put("ownerId", book.getOwner() != null ? book.getOwner().getId() : null);
        return map;
    }
}