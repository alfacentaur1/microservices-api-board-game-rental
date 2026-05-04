package fel.cvut.nss.user_service.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * @author Matěj Kovařík
 */
public record LoginRequestDTO(
        @NotBlank String username,
        @NotBlank String password
) {}