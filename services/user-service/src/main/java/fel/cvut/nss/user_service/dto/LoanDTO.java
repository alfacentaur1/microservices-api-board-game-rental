package fel.cvut.nss.user_service.dto;

import java.time.LocalDate;

public record LoanDTO(
        Long id,
        LocalDate borrowedAt,
        LocalDate dueDate,
        LocalDate returnedAt,
        String status,
        String paymentStatus
) {}