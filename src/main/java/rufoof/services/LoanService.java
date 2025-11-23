// PATH: src/main/java/services/LoanService.java
package rufoof.services;

import rufoof.entities.Loan;
import rufoof.entities.Book;
import rufoof.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rufoof.repositories.LoanRepository;
import rufoof.repositories.BookRepository;
import rufoof.repositories.UserRepository;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * LoanService: request, return, renew, demand back, rate, pay fine.
 * Business rules included: restrict user on unpaid fine, auto-extend on renew (MVP),
 * demand back sets due date to tomorrow.
 */
@Service
@Transactional
public class LoanService {
    @Autowired private LoanRepository loanRepo;
    @Autowired private BookRepository bookRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private FineService fineService;

    // Request a loan: create ACTIVE loan and update book status
    public Loan requestLoan(Long borrowerId, Long bookId) {
        User borrower = userRepo.findById(borrowerId).orElseThrow(() -> new RuntimeException("Borrower not found"));
        Book book = bookRepo.findById(bookId).orElseThrow(() -> new RuntimeException("Book not found"));
        if (book.getStatus() == Book.BookStatus.ISSUED) throw new RuntimeException("Book already issued");
        if (borrower.isRestricted()) throw new RuntimeException("Borrower restricted");
        Loan loan = new Loan();
        loan.setBook(book);
        loan.setBorrower(borrower);
        loan.setOwner(book.getOwner());
        loan.setIssueDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));
        loan.setStatus(Loan.Status.ACTIVE);
        book.setStatus(Book.BookStatus.ISSUED);
        bookRepo.save(book);
        return loanRepo.save(loan);
    }

    // Return loan and compute fine; restrict borrower if fine > 0
    public void returnLoan(String loanId, Long actorUserId) {
        Loan loan = loanRepo.findById(loanId).orElseThrow(() -> new RuntimeException("Loan not found"));
        if (loan.getStatus() != Loan.Status.ACTIVE && loan.getStatus() != Loan.Status.OVERDUE)
            throw new RuntimeException("Loan not active");
        loan.setReturnedDate(LocalDate.now());
        double fine = fineService.calculateFine(loan);
        loan.setFineAmount(fine);
        loan.setStatus(Loan.Status.COMPLETE);
        Book book = loan.getBook();
        book.setStatus(Book.BookStatus.AVAILABLE);
        bookRepo.save(book);
        loanRepo.save(loan);
        if (fine > 0.0) {
            userRepo.findById(loan.getBorrower().getId()).ifPresent(u -> { u.setRestricted(true); userRepo.save(u); });
        }
    }

    public void payFine(String loanId, Long payerId) {
        Loan loan = loanRepo.findById(loanId).orElseThrow(() -> new RuntimeException("Loan not found"));
        if (loan.getFineAmount() <= 0.0) throw new RuntimeException("No fine to pay");
        loan.setFineAmount(0.0);
        loanRepo.save(loan);
        userRepo.findById(payerId).ifPresent(u -> { u.setRestricted(false); userRepo.save(u); });
    }

    // Renew loan (MVP: auto-approve extend +7 days)
    public void renewLoan(String loanId, Long borrowerId) {
        Loan loan = loanRepo.findById(loanId).orElseThrow(() -> new RuntimeException("Loan not found"));
        if (!loan.getBorrower().getId().equals(borrowerId)) throw new RuntimeException("Not borrower");
        loan.setDueDate(loan.getDueDate().plusDays(7));
        loanRepo.save(loan);
    }

    // Demand book back: find active loan for the book and set due date to next day
    public void demandBookBack(Long bookId, Long ownerId) {
        List<Loan> loans = loanRepo.findByOwnerId(ownerId);
        for (Loan l : loans) {
            if (l.getBook().getId().equals(bookId) && l.getStatus() == Loan.Status.ACTIVE) {
                l.setDueDate(LocalDate.now().plusDays(1));
                loanRepo.save(l);
                System.out.println("Demanded book back from " + l.getBorrower().getEmail());
            }
        }
    }

    public List<Loan> findByBorrower(Long id) { return loanRepo.findByBorrowerId(id); }
    public List<Loan> findLentByOwner(Long ownerId) { return loanRepo.findByOwnerId(ownerId); }
    public List<Loan> findHistoryByUser(Long userId) {
        List<Loan> a = loanRepo.findByBorrowerId(userId);
        List<Loan> b = loanRepo.findByOwnerId(userId);
        a.addAll(b);
        return a;
    }

    // Rating: borrower rates owner or owner rates borrower after COMPLETE loan
    public void rateLoan(String loanId, Long raterId, int rating, String feedback) {
        Loan l = loanRepo.findById(loanId).orElseThrow(() -> new RuntimeException("Loan not found"));
        if (l.getStatus() != Loan.Status.COMPLETE) throw new RuntimeException("Loan not complete");
        if (l.getBorrower() != null && l.getBorrower().getId().equals(raterId) && l.getOwner()!=null) {
            User owner = l.getOwner();
            owner.addRating(rating);
            userRepo.save(owner);
        } else if (l.getOwner()!=null && l.getOwner().getId().equals(raterId) && l.getBorrower()!=null) {
            User borrower = l.getBorrower();
            borrower.addRating(rating);
            userRepo.save(borrower);
        } else {
            throw new RuntimeException("Rater not part of transaction");
        }
        // feedback persistence omitted for brevity
    }
}
