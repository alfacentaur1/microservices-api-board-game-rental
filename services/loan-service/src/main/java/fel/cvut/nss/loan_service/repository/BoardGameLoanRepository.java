package fel.cvut.nss.loan_service.repository;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BoardGameLoanRepository extends JpaRepository<BoardGameLoan, Long> {

}
