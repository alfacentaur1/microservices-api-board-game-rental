package fel.cvut.nss.loan_service.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Creates a new loan request.
 * Contains validation constraints to ensure correct input data.
 */
public record CreateLoanRequestDTO (
    @NotNull
    Long boardGameId,

    @NotNull
    @Future
    LocalDate dueDate,

    @NotNull
    @Positive
    Long paymentMethodId,

    @Size(max = 500)
    String note
) {}