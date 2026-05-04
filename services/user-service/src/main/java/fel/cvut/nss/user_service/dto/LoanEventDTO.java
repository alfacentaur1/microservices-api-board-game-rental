package fel.cvut.nss.user_service.dto;

import fel.cvut.nss.user_service.model.LOAN_EVENT_TYPE;
import fel.cvut.nss.user_service.model.LOAN_STATUS;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author Matěj Kovařík
 */
public record LoanEventDTO(
        LOAN_EVENT_TYPE eventType,
        Long loanId,
        Long userId,
        Long boardGameId,
        LOAN_STATUS status,
        LocalDate dueDate,
        LocalDate returnedAt,
        LocalDateTime occurredAt
) {
}
