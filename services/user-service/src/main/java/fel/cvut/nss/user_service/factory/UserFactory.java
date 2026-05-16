package fel.cvut.nss.user_service.factory;

import fel.cvut.nss.user_service.dto.UserRequestDTO;
import fel.cvut.nss.user_service.model.Address;
import fel.cvut.nss.user_service.model.USER_ROLE;
import fel.cvut.nss.user_service.model.User;
import org.springframework.stereotype.Component;

/**
 * Factory for creating user entities from registration data.
 * Keeps the object construction logic in one place and away from the Keycloak orchestration code.
 */
@Component
public class UserFactory {

    /**
     * Creates a new local user profile with a default karma score and an address snapshot.
     *
     * @param dto registration payload
     * @param role resolved user role
     * @return fully initialized user entity
     */
    public User createRegisteredUser(UserRequestDTO dto, USER_ROLE role) {
        User user = new User();
        user.setEmail(dto.email());
        user.setUsername(dto.username());
        user.setPhoneNumber(dto.phoneNumber());
        user.setKarma(0);
        user.setUserRole(role != null ? role : USER_ROLE.ROLE_REGISTERED);
        user.setAddress(createAddress(dto));
        return user;
    }

    /**
     * Creates an address snapshot from registration data.
     *
     * @param dto registration payload
     * @return initialized address entity
     */
    private Address createAddress(UserRequestDTO dto) {
        Address address = new Address();
        address.setCity(dto.city());
        address.setCountry(dto.country());
        address.setPostalCode(dto.postalCode());
        address.setStreet(dto.street());
        address.setStreetNumber(dto.streetNumber());
        return address;
    }
}

