// PATH: src/main/java/ui/ConsoleUiAdapter.java
package rufoof.ui;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import rufoof.services.UserService;
import rufoof.services.BookService;
import rufoof.services.LoanService;
import rufoof.services.FineService;
import rufoof.entities.User;
import rufoof.entities.Book;
import rufoof.entities.Loan;
import rufoof.util.DataSeeder;

import java.util.Optional;
import java.util.Scanner;
import java.util.List;

/**
 * Console UI adapter: small menu-driven console to exercise flows quickly.
 * Calls service-layer beans directly (no HTTP).
 */
@Component
public class ConsoleUiAdapter implements UiAdapter {

    @Autowired private UserService userService;
    @Autowired private BookService bookService;
    @Autowired private LoanService loanService;
    @Autowired private FineService fineService;

    private final Scanner scanner = new Scanner(System.in);
    private User currentUser = null;

    @Override
    public void start() {
        // Seed initial data for fast testing
        DataSeeder.seed(userService, bookService);

        // Run main loop
        mainLoop();
    }

    private void mainLoop() {
        while (true) {
            if (currentUser == null) {
                System.out.println("\nRufoof - 1:Register 2:Login 3:RequestReset 0:Exit");
                String opt = scanner.nextLine().trim();
                if ("1".equals(opt)) register();
                else if ("2".equals(opt)) login();
                else if ("3".equals(opt)) requestReset();
                else if ("0".equals(opt)) { System.out.println("Bye."); break; }
            } else {
                showDashboard();
            }
        }
    }

    private void register() {
        System.out.print("Name: "); String name = scanner.nextLine().trim();
        System.out.print("Email: "); String email = scanner.nextLine().trim();
        System.out.print("Password: "); String pass = scanner.nextLine().trim();
        User u = userService.register(name, email, pass);
        System.out.println("Registered id=" + u.getId());
    }

    private void login() {
        System.out.print("Email: "); String email = scanner.nextLine().trim();
        System.out.print("Password: "); String pass = scanner.nextLine().trim();
        Optional<User> ou = userService.authenticate(email, pass);
        if (ou.isPresent()) {
            currentUser = ou.get();
            System.out.println("Login success. Welcome " + currentUser.getName());
        } else {
            System.out.println("Invalid credentials. Try again.");
        }
    }

    private void requestReset() {
        System.out.print("Email for reset: "); String email = scanner.nextLine().trim();
        userService.requestPasswordReset(email);
        System.out.println("If account exists, reset link printed to console or emailed.");
    }

    private void showDashboard() {
        System.out.println("\nDashboard - 1:Search 2:AddBook 3:OwnedBooks 4:LentBooks 5:MyLoans 6:LoanHistory");
        System.out.println("7:RequestLoan 8:ReturnLoan 9:PayFine 10:Rate 11:Renew 12:DemandBack 13:RemoveBook");
        System.out.println("14:SuggestFeature 15:Logout 0:Exit");
        String opt = scanner.nextLine().trim();
        try {
            switch (opt) {
                case "1": search(); break;
                case "2": addBook(); break;
                case "3": ownedBooks(); break;
                case "4": lentBooks(); break;
                case "5": myLoans(); break;
                case "6": loanHistory(); break;
                case "7": requestLoan(); break;
                case "8": returnLoan(); break;
                case "9": payFine(); break;
                case "10": rate(); break;
                case "11": renew(); break;
                case "12": demandBack(); break;
                case "13": removeBook(); break;
                case "14": suggestFeature(); break;
                case "15": logout(); break;
                case "0": System.exit(0);
                default: System.out.println("Unknown option");
            }
        } catch (RuntimeException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void search() {
        System.out.print("Query (title part): "); String q = scanner.nextLine().trim();
        List<Book> results = bookService.searchByTitle(q);
        for (Book b : results) {
            System.out.printf("%d) %s — %s (status=%s)%n", b.getId(), b.getTitle(), safe(b.getAuthor()), b.getStatus());
        }
    }

    private void addBook() {
        System.out.print("Title: "); String t = scanner.nextLine().trim();
        System.out.print("Author: "); String a = scanner.nextLine().trim();
        Book b = bookService.createBook(t, a, currentUser.getId());
        System.out.println("Added book id=" + b.getId());
    }

    private void ownedBooks() {
        List<Book> list = bookService.findByOwnerId(currentUser.getId());
        System.out.println("Owned books:");
        for (Book b : list) {
            System.out.printf("%d) %s — %s (status=%s)%n", b.getId(), b.getTitle(), safe(b.getAuthor()), b.getStatus());
        }
    }

    private void lentBooks() {
        List<Loan> list = loanService.findLentByOwner(currentUser.getId());
        System.out.println("Lent books:");
        list.forEach(l -> System.out.printf("%s) %s -> %s due=%s status=%s%n",
                l.getId(), l.getBook().getTitle(), l.getBorrower().getEmail(), l.getDueDate(), l.getStatus()));
    }

    private void myLoans() {
        List<Loan> list = loanService.findByBorrower(currentUser.getId());
        System.out.println("My loans:");
        list.forEach(l -> System.out.printf("%s) %s from %s due=%s status=%s fine=%.2f%n",
                l.getId(), l.getBook().getTitle(), l.getOwner()!=null?l.getOwner().getEmail():"n/a", l.getDueDate(), l.getStatus(), l.getFineAmount()));
    }

    private void loanHistory() {
        List<Loan> list = loanService.findHistoryByUser(currentUser.getId());
        System.out.println("Loan history:");
        list.forEach(l -> System.out.printf("%s) book=%s owner=%s borrower=%s status=%s%n",
                l.getId(), l.getBook().getTitle(), l.getOwner()!=null?l.getOwner().getEmail():"n/a",
                l.getBorrower()!=null?l.getBorrower().getEmail():"n/a", l.getStatus()));
    }

    private void requestLoan() {
        System.out.print("Book ID: "); long bookId = Long.parseLong(scanner.nextLine().trim());
        Loan loan = loanService.requestLoan(currentUser.getId(), bookId);
        System.out.println("Loan created id=" + loan.getId());
    }

    private void returnLoan() {
        System.out.print("Loan id: "); String loanId = scanner.nextLine().trim();
        loanService.returnLoan(loanId, currentUser.getId());
        System.out.println("Return processed.");
    }

    private void payFine() {
        System.out.print("Loan id: "); String loanId = scanner.nextLine().trim();
        loanService.payFine(loanId, currentUser.getId());
        System.out.println("Fine paid.");
    }

    private void rate() {
        System.out.print("Loan id: "); String loanId = scanner.nextLine().trim();
        System.out.print("Rating (1-5): "); int r = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Feedback: "); String fb = scanner.nextLine();
        loanService.rateLoan(loanId, currentUser.getId(), r, fb);
        System.out.println("Rating saved.");
    }

    private void renew() {
        System.out.print("Loan id: "); String loanId = scanner.nextLine().trim();
        loanService.renewLoan(loanId, currentUser.getId());
        System.out.println("Renew requested (auto-approved in MVP).");
    }

    private void demandBack() {
        System.out.print("Book id to demand back: "); long bookId = Long.parseLong(scanner.nextLine().trim());
        loanService.demandBookBack(bookId, currentUser.getId());
        System.out.println("Demand placed.");
    }

    private void removeBook() {
        System.out.print("Book id to remove: "); long bookId = Long.parseLong(scanner.nextLine().trim());
        System.out.print("Reason: "); String reason = scanner.nextLine();
        bookService.removeBook(bookId, currentUser.getId(), reason);
        System.out.println("Book removed.");
    }

    private void suggestFeature() {
        System.out.print("Feature suggestion: "); String s = scanner.nextLine();
        // For demo, suggestions are printed; in production persist them
        System.out.println("Suggestion saved: " + s);
    }

    private void logout() { this.currentUser = null; System.out.println("Logged out."); }

    private String safe(String s) { return s==null?"":s; }
}
