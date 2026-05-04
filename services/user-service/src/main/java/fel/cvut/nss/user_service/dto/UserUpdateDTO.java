package fel.cvut.nss.user_service.dto;

import jakarta.validation.constraints.*;

/**
 * @author Matěj Kovařík
 */
public record UserUpdateDTO(
        @NotBlank(message = "Phone number is required")
        String phoneNumber,
        @NotBlank(message = "City is required")
        String city,
        @NotBlank(message = "Country is required")
        String country,
        @NotNull(message = "Postal code is required")
        Integer postalCode,
        @NotBlank(message = "Street is required")
        String street,
        @NotBlank(message = "Street number is required")
        String streetNumber
) {}