package fel.cvut.nss.user_service.service;

import fel.cvut.nss.user_service.dto.UserRequestDTO;
import fel.cvut.nss.user_service.exception.UserAlreadyExistsException;
import fel.cvut.nss.user_service.model.Address;
import fel.cvut.nss.user_service.model.USER_ROLE;
import fel.cvut.nss.user_service.model.User;
import fel.cvut.nss.user_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.ws.rs.core.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
/**
 * @author Matěj Kovařík
 */
public class KeycloakUserService {

    private final UserRepository userRepository;

    @Value("${keycloak.server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    /**
     * Creates a new Keycloak-backed user service.
     *
     * @param userRepository repository used to persist local user data
     */
    public KeycloakUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Creates a user account in Keycloak using admin credentials.
     *
     * @param username username to create
     * @param email email address to assign
     * @param password initial password
     * @throws RuntimeException when Keycloak rejects the creation request
     */
    public void createUser(String username, String email, String password) throws RuntimeException {
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm("master")
                .clientId("admin-cli")
                .username("admin")
                .password("admin")
                .build();

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false);

        UserRepresentation user = new UserRepresentation();
        user.setUsername(username);
        user.setEmail(email);
        user.setEnabled(true);
        user.setCredentials(List.of(credential));

        Response response = keycloak.realm(realm).users().create(user);

        if (response.getStatus() != 201) {
            throw new RuntimeException("Failed to create user in Keycloak, status: " + response.getStatus());
        }
    }

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    /**
     * Authenticates a user and returns access token data.
     *
     * @param username username used for login
     * @param password password used for login
     * @return token payload containing access and refresh tokens
     */
    public Map<String, Object> login(String username, String password) {
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .username(username)
                .password(password)
                .grantType("password")
                .build();

        AccessTokenResponse tokenResponse = keycloak.tokenManager().getAccessToken();

        Map<String, Object> result = new HashMap<>();
        result.put("access_token", tokenResponse.getToken());
        result.put("refresh_token", tokenResponse.getRefreshToken());
        result.put("expires_in", tokenResponse.getExpiresIn());
        return result;
    }

    /**
     * Registers a user in Keycloak and stores the local profile snapshot.
     *
     * @param dto registration payload
     * @return persisted local user entity
     * @throws UserAlreadyExistsException when the email or username already exists locally
     * @throws RuntimeException when Keycloak rejects the creation request
     */
    @Transactional
    public User registerUser(UserRequestDTO dto) {
        if (Boolean.TRUE.equals(userRepository.existsByEmail(dto.email()))) {
            throw new UserAlreadyExistsException("Email already in use");
        }
        if (userRepository.existsByUsername(dto.username())) {
            throw new UserAlreadyExistsException("Username already in use");
        }

        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm("master")
                .clientId("admin-cli")
                .username("admin")
                .password("admin")
                .build();

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(dto.password());
        credential.setTemporary(false);

        UserRepresentation keycloakUser = new UserRepresentation();
        keycloakUser.setUsername(dto.username());
        keycloakUser.setEmail(dto.email());
        keycloakUser.setEnabled(true);
        keycloakUser.setCredentials(List.of(credential));

        Response response = keycloak.realm(realm).users().create(keycloakUser);
        if (response.getStatus() != 201) {
            throw new RuntimeException("Failed to create user in Keycloak, status: " + response.getStatus());
        }

        USER_ROLE role = dto.userRole() != null ? dto.userRole() : USER_ROLE.ROLE_REGISTERED;
        String userId = response.getLocation().getPath().replaceAll(".*/", "");
        RoleRepresentation roleRepresentation = keycloak.realm(realm).roles().get(role.name()).toRepresentation();
        keycloak.realm(realm).users().get(userId).roles().realmLevel().add(List.of(roleRepresentation));

        User user = new User();
        user.setEmail(dto.email());
        user.setUsername(dto.username());
        user.setPhoneNumber(dto.phoneNumber());
        user.setKarma(0);
        user.setUserRole(role);

        Address address = new Address();
        address.setCity(dto.city());
        address.setCountry(dto.country());
        address.setPostalCode(dto.postalCode());
        address.setStreet(dto.street());
        address.setStreetNumber(dto.streetNumber());

        user.setAddress(address);

        return userRepository.save(user);
    }
}