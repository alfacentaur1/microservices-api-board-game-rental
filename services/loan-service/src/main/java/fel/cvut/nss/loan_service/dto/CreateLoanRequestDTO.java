package fel.cvut.nss.loan_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateLoanRequestDTO (
    @NotNull
    Long boardGameId,

    @NotNull
    LocalDate dueDate,

    @Size(max = 500)
    String note
) {}
