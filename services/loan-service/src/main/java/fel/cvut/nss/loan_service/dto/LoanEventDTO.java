package fel.cvut.nss.loan_service.dto;

import fel.cvut.nss.loan_service.model.LOAN_EVENT_TYPE;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents an event related to a loan lifecycle.
 * Transmitted over Kafka to inform other services of changes in the loan state.
 */
public record LoanEventDTO(
        LOAN_EVENT_TYPE eventType,
        Long loanId,
        Long userId,
        Long boardGameId,
        LOAN_STATUS status,
        LocalDate dueDate,
        LocalDate returnedAt,
        LocalDateTime createdAt,
        BigDecimal dailyPrice
) {}