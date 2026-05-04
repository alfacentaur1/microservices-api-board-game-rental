package fel.cvut.nss.user_service.dto;

import java.time.LocalDate;

/**
 * @author Matěj Kovařík
 */
public record LoanDTO(
        Long id,
        LocalDate borrowedAt,
        LocalDate dueDate,
        LocalDate returnedAt,
        String status,
        String paymentStatus
) {}