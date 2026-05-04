package fel.cvut.nss.user_service.dto;

import fel.cvut.nss.user_service.model.Address;

/**
 * @author Matěj Kovařík
 */
public record AddressDTO(
        String city,
        String country,
        Integer postalCode,
        String street,
        String streetNumber
) {
    public static AddressDTO fromEntity(Address address) {
        if (address == null) return null;
        return new AddressDTO(
                address.getCity(),
                address.getCountry(),
                address.getPostalCode(),
                address.getStreet(),
                address.getStreetNumber()
        );
    }
}