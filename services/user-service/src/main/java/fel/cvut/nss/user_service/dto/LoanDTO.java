package fel.cvut.nss.user_service.dto;

import java.time.LocalDate;

/**
 * Loan snapshot returned by the loan service.
 */
public record LoanDTO(
        Long id,
        LocalDate borrowedAt,
        LocalDate dueDate,
        LocalDate returnedAt,
        String status,
        String paymentStatus
) {}