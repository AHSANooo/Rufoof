// PATH: src/main/java/services/FineService.java
package rufoof.services;

import rufoof.entities.Loan;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Fine policy implementation: Rs 5 per day after due date.
 */
@Service
public class FineService {
    private static final double PER_DAY = 5.0;

    public double calculateFine(Loan loan) {
        LocalDate returned = loan.getReturnedDate() != null ? loan.getReturnedDate() : LocalDate.now();
        if (loan.getDueDate() == null) return 0.0;
        if (!returned.isAfter(loan.getDueDate())) return 0.0;
        long days = ChronoUnit.DAYS.between(loan.getDueDate(), returned);
        return days * PER_DAY;
    }
}
