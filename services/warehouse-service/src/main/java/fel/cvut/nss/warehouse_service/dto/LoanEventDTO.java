package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.LOAN_EVENT_TYPE;
import fel.cvut.nss.warehouse_service.model.LOAN_STATUS;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
