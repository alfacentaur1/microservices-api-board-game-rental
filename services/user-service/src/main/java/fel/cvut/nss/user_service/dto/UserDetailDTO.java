package fel.cvut.nss.user_service.dto;

import fel.cvut.nss.user_service.model.User;
import java.util.List;

/**
 * Detailed user profile returned by the user service.
 */
public record UserDetailDTO(
        String username,
        String phoneNumber,
        Integer karma,
        List<LoanDTO> loans,
        AddressDTO address
        ) {
    /**
     * Creates a user detail DTO from a user entity and loan data.
     *
     * @param user user entity
     * @param loans list of user loans
     * @return mapped user detail DTO
     */
    public static UserDetailDTO fromEntity(User user, List<LoanDTO> loans) {
        return new UserDetailDTO(
                        user.getUsername(),
                        user.getPhoneNumber(),
                        user.getKarma(),
                loans,
                AddressDTO.fromEntity(user.getAddress())
                );
    }
}