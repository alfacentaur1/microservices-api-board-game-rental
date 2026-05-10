package fel.cvut.nss.user_service.dto;

import fel.cvut.nss.user_service.model.Address;

/**
 * Address payload returned by the user service.
 */
public record AddressDTO(
        String city,
        String country,
        Integer postalCode,
        String street,
        String streetNumber
) {
    /**
     * Creates an address DTO from an address entity.
     *
     * @param address address entity
     * @return mapped address DTO, or null when the input is null
     */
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