package fel.cvut.nss.loan_service.dto;

/**
 * Represents internal user details.
 * Used for inter-service communication to check user eligibility (e.g., karma).
 */
public record UserInternalDTO(
        Long id,
        String username,
        Integer karma
) {
}