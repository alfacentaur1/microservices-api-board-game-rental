package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.Address;

/**
 * Data transfer object containing warehouse address information.
 *
 * @param city city name
 * @param country country name
 * @param postalCode postal code
 * @param street street name
 * @param streetNumber street number
 *
 * @author Matěj Kovařík
 */
public record AddressDTO(
        String city,
        String country,
        Integer postalCode,
        String street,
        String streetNumber
) {
    /**
     * Converts this DTO to an address entity.
     *
     * @return address entity with DTO data
     */
    public Address toEntity() {
        return new Address(city, country, postalCode, street, streetNumber);
    }

    /**
     * Creates address DTO data from an address entity.
     *
     * @param address entity to convert
     */
    public AddressDTO(Address address) {
        this(address.getCity(), address.getCountry(), address.getPostalCode(), address.getStreet(), address.getStreetNumber());
    }
}
