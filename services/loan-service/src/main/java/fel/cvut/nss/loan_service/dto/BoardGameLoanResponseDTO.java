package fel.cvut.nss.loan_service.dto;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;

import java.time.LocalDate;

/**
 * The response details of a board game loan.
 * Maps entity data to a format suitable for API responses.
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
    /**
     * Converts a {@link BoardGameLoan} entity to its corresponding response DTO.
     *
     * @param loan the board game loan entity
     * @return the mapped response DTO
     */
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