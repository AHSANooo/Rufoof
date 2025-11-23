// PATH: src/main/java/repositories/LoanRepository.java
package rufoof.repositories;
import rufoof.entities.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LoanRepository extends JpaRepository<Loan, String> {
    List<Loan> findByBorrowerId(Long borrowerId);
    List<Loan> findByOwnerId(Long ownerId);
}
