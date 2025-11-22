package models;

import java.util.ArrayList;
import java.util.List;

public class MockData {
    public static List<User> users = new ArrayList<>();
    public static List<Book> books = new ArrayList<>();
    public static List<Loan> loans = new ArrayList<>();
    public static List<Suggestion> suggestions = new ArrayList<>();
    public static User currentUser;

    static {
        // Seed Users
        users.add(new User("admin@rufoof.com", "admin123", "System Admin", "ADMIN"));
        users.add(new User("user@rufoof.com", "user123", "John Doe", "USER"));
        users.add(new User("jane@rufoof.com", "jane123", "Jane Smith", "USER"));

        // Seed Books
        books.add(new Book("The Great Gatsby", "F. Scott Fitzgerald", "Classic", true, "user@rufoof.com"));
        books.add(new Book("Clean Code", "Robert C. Martin", "Tech", true, "jane@rufoof.com"));
        books.add(new Book("Java Concurrency", "Brian Goetz", "Tech", false, "user@rufoof.com"));

        // Seed Loans
        loans.add(new Loan(books.get(2), users.get(2), users.get(1))); // Jane requests Java Concurrency from User
    }

    public static User login(String email, String password) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password)) {
                currentUser = u;
                return u;
            }
        }
        return null;
    }

    public static void addUser(String email, String password, String name) {
        users.add(new User(email, password, name, "USER"));
    }
}
