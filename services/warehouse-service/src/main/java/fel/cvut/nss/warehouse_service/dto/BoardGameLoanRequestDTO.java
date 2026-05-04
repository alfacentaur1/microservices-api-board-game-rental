package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.LOAN_STATUS;

import java.time.LocalDate;

/**
 * Loan service data describing a board game loan.
 *
 * @param id loan identifier
 * @param userId identifier of the user who requested the loan
 * @param boardGameId identifier of the borrowed board game
 * @param requestedAt date when the loan was requested
 * @param borrowedAt date when the board game was borrowed
 * @param dueDate expected return date
 * @param returnedAt actual return date, if the item was returned
 * @param note optional note attached to the loan
 * @param status current loan status
 *
 * @author Matěj Kovařík
 */
public record BoardGameLoanRequestDTO (
        Long id,
        Long userId,
        Long boardGameId,
        LocalDate requestedAt,
        LocalDate borrowedAt,
        LocalDate dueDate,
        LocalDate returnedAt,
        String note,
        LOAN_STATUS status
) {

}
