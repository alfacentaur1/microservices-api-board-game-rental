package fel.cvut.nss.user_service.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Login credentials used to obtain Keycloak tokens.
 *
 * @param username username used for authentication
 * @param password password used for authentication
 */
public record LoginRequestDTO(
        @NotBlank String username,
        @NotBlank String password
) {}