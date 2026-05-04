package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.LOAN_EVENT_TYPE;
import fel.cvut.nss.warehouse_service.model.LOAN_STATUS;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data transferred from the loan service through Kafka loan events.
 *
 * @param eventType type of loan event that occurred
 * @param loanId identifier of the loan
 * @param userId identifier of the user connected with the loan
 * @param boardGameId identifier of the borrowed board game
 * @param status current loan status
 * @param dueDate expected return date
 * @param returnedAt actual return date, if the item was returned
 * @param occurredAt timestamp when the event was created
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
