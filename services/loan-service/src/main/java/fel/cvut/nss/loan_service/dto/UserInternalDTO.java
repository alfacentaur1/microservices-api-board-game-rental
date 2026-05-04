package fel.cvut.nss.loan_service.dto;

/**
 * @author Matěj Kovařík
 */
public record UserInternalDTO(
        Long id,
        String username,
        Integer karma
) {
}
