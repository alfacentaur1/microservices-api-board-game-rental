package fel.cvut.nss.loan_service.repository;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/**
 * Repository for managing board game loans.
 */
@Repository
/**
 * @author Matěj Kovařík
 */
public interface BoardGameLoanRepository extends JpaRepository<BoardGameLoan, Long> {

    /**
     * Checks if a board game is currently associated with any loans in the given statuses.
     * Used as a temporary availability check before allowing a new loan request.
     *
     * @param boardGameId the ID of the board game to check
     * @param statuses    a collection of statuses considered as "active" (e.g., PENDING, IN_BORROW)
     * @return true if an active loan exists for the board game, false otherwise
     */
    boolean existsByBoardGameIdAndStatusIn(
            Long boardGameId,
            Collection<LOAN_STATUS> statuses
    );

    /**
     * Retrieves all loans that currently have the specified status.
     *
     * @param status the status to filter by
     * @return a list of loans matching the status
     */
    List<BoardGameLoan> findByStatus(LOAN_STATUS status);
}