package fel.cvut.nss.loan_service.dto;

import java.util.List;

/**
 * Represents public details of a user.
 * Used for receiving user data from the User Service.
 */
public record UserDetailDTO(
        String username,
        String phoneNumber,
        Integer karma,
        List<Object> loans,
        Object address
) {
}