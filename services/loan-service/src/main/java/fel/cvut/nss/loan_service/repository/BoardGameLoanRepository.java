package fel.cvut.nss.loan_service.repository;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
/**
 * @author Matěj Kovařík
 */
public interface BoardGameLoanRepository extends JpaRepository<BoardGameLoan, Long> {

    // a temporary availability check for now :)
    boolean existsByBoardGameIdAndStatusIn(
            Long boardGameId,
            Collection<LOAN_STATUS> statuses
    );

    List<BoardGameLoan> findByStatus(LOAN_STATUS status);
}
