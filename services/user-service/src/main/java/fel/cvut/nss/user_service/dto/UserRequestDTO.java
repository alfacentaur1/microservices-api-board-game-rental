package fel.cvut.nss.user_service.dto;

import jakarta.validation.constraints.*;

public record UserRequestDTO(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
        String username,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "\\+?[0-9]{9,15}", message = "Invalid phone number format")
        String phoneNumber,

        @NotBlank(message = "City is required")
        String city,

        @NotBlank(message = "Country is required")
        String country,

        @NotNull(message = "Postal code is required")
        @Positive(message = "Postal code must be a positive number")
        Integer postalCode,

        @NotBlank(message = "Street is required")
        String street,

        @NotBlank(message = "Street number is required")
        String streetNumber
) {}