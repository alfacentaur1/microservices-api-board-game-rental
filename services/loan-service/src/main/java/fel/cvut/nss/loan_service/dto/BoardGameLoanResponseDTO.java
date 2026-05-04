package fel.cvut.nss.loan_service.dto;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;

import java.time.LocalDate;

/**
 * @author Matěj Kovařík
 */
public record BoardGameLoanResponseDTO (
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
    public static BoardGameLoanResponseDTO fromEntity(BoardGameLoan loan) {
        return new BoardGameLoanResponseDTO(
                loan.getId(),
                loan.getUserId(),
                loan.getBoardGameId(),
                loan.getRequestedAt(),
                loan.getBorrowedAt(),
                loan.getDueDate(),
                loan.getReturnedAt(),
                loan.getNote(),
                loan.getStatus()
        );
    }
}
