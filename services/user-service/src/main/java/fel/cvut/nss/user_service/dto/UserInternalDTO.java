package fel.cvut.nss.user_service.dto;

public record UserInternalDTO(
        Long id,
        String username,
        Integer karma
) {
}
