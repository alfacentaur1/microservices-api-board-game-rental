package fel.cvut.nss.user_service.dto;

public record UserRequestDTO(
        String email,
        String username,
        String phoneNumber,
        String city,
        String country,
        Integer postalCode,
        String street,
        String streetNumber
) {}