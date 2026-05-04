package fel.cvut.nss.user_service.dto;

import fel.cvut.nss.user_service.model.User;
import java.util.List;

/**
 * @author Matěj Kovařík
 */
public record UserDetailDTO(
        String username,
        String phoneNumber,
        Integer karma,
        List<LoanDTO> loans,
        AddressDTO address
        ) {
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