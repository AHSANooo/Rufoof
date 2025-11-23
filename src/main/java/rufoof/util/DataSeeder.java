// PATH: src/main/java/util/DataSeeder.java
package rufoof.util;

import rufoof.services.UserService;
import rufoof.services.BookService;

/**
 * Simple seeder to create initial users/books for quick console testing.
 */
public class DataSeeder {
    public static void seed(UserService userService, BookService bookService) {
        // create test users if not exist
        var alice = userService.createIfNotExists("Alice","alice@example.com","password");
        var bob = userService.createIfNotExists("Bob","bob@example.com","password");
        if (bookService.searchByTitle("").isEmpty()) {
            bookService.createBook("The Alchemist","Paulo Coelho", alice.getId());
            bookService.createBook("A Brief History of Time","Stephen Hawking", bob.getId());
        }
    }
}
