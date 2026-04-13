package fel.cvut.nss.user_service.dto;

public record UserUpdateDTO(
        String phoneNumber,
        String city,
        String country,
        Integer postalCode,
        String street,
        String streetNumber
) {}