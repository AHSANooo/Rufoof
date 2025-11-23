// PATH: src/main/java/rufoof/controllers/LoanController.java
package rufoof.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rufoof.entities.Loan;
import rufoof.services.LoanService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/loans")
@CrossOrigin(origins = "*")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @PostMapping("/request")
    public ResponseEntity<?> requestLoan(@RequestBody Map<String, Object> payload) {
        try {
            Long borrowerId = Long.parseLong(payload.get("borrowerId").toString());
            Long bookId = Long.parseLong(payload.get("bookId").toString());

            Loan loan = loanService.requestLoan(borrowerId, bookId);
            return ResponseEntity.ok(loanToMap(loan));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/borrower/{borrowerId}")
    public ResponseEntity<?> getBorrowerLoans(@PathVariable Long borrowerId) {
        List<Loan> loans = loanService.findByBorrower(borrowerId);
        return ResponseEntity.ok(loans.stream()
                .map(this::loanToMap)
                .collect(Collectors.toList()));
    }

    @GetMapping("/lender/{ownerId}")
    public ResponseEntity<?> getLenderLoans(@PathVariable Long ownerId) {
        List<Loan> loans = loanService.findLentByOwner(ownerId);
        return ResponseEntity.ok(loans.stream()
                .map(this::loanToMap)
                .collect(Collectors.toList()));
    }

    @PostMapping("/{loanId}/return")
    public ResponseEntity<?> returnLoan(
            @PathVariable String loanId,
            @RequestParam Long actorUserId) {
        try {
            loanService.returnLoan(loanId, actorUserId);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/{loanId}/pay-fine")
    public ResponseEntity<?> payFine(
            @PathVariable String loanId,
            @RequestParam Long payerId) {
        try {
            loanService.payFine(loanId, payerId);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/{loanId}/renew")
    public ResponseEntity<?> renewLoan(
            @PathVariable String loanId,
            @RequestParam Long borrowerId) {
        try {
            loanService.renewLoan(loanId, borrowerId);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/{loanId}/rate")
    public ResponseEntity<?> rateLoan(
            @PathVariable String loanId,
            @RequestBody Map<String, Object> payload) {
        try {
            Long raterId = Long.parseLong(payload.get("raterId").toString());
            int rating = Integer.parseInt(payload.get("rating").toString());
            String feedback = (String) payload.getOrDefault("feedback", "");

            loanService.rateLoan(loanId, raterId, rating, feedback);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/demand-back/{bookId}")
    public ResponseEntity<?> demandBack(
            @PathVariable Long bookId,
            @RequestParam Long ownerId) {
        try {
            loanService.demandBookBack(bookId, ownerId);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    private Map<String, Object> loanToMap(Loan loan) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", loan.getId());
        map.put("bookTitle", loan.getBook().getTitle());
        map.put("bookId", loan.getBook().getId());
        map.put("borrowerName", loan.getBorrower() != null ? loan.getBorrower().getName() : null);
        map.put("borrowerEmail", loan.getBorrower() != null ? loan.getBorrower().getEmail() : null);
        map.put("lenderName", loan.getOwner() != null ? loan.getOwner().getName() : null);
        map.put("lenderEmail", loan.getOwner() != null ? loan.getOwner().getEmail() : null);
        map.put("issueDate", loan.getIssueDate() != null ? loan.getIssueDate().toString() : null);
        map.put("dueDate", loan.getDueDate() != null ? loan.getDueDate().toString() : null);
        map.put("returnedDate", loan.getReturnedDate() != null ? loan.getReturnedDate().toString() : null);
        map.put("status", loan.getStatus().toString());
        map.put("fineAmount", loan.getFineAmount());
        return map;
    }
}