package fel.cvut.nss.loan_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateLoanRequestDTO (
    // TODO later: for now, userId is provided in the request body; later it should be derived from the authenticated user (security context)
    @NotNull
    Long userId,

    @NotNull
    Long boardGameId,

    @NotNull
    LocalDate dueDate,

    @Size(max = 500)
    String note
) {}
