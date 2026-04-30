package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.Address;

public record AddressDTO(
        String city,
        String country,
        Integer postalCode,
        String street,
        String streetNumber
) {
    public Address toEntity() {
        return new Address(city, country, postalCode, street, streetNumber);
    }

    public AddressDTO(Address address) {
        this(address.getCity(), address.getCountry(), address.getPostalCode(), address.getStreet(), address.getStreetNumber());
    }
}
