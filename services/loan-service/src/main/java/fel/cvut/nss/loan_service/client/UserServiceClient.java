package fel.cvut.nss.loan_service.client;

import fel.cvut.nss.loan_service.dto.UserDetailDTO;
import fel.cvut.nss.loan_service.dto.UserInternalDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Client for communicating with the User Service.
 * Provides methods for retrieving user details and internal user data.
 */
@Component
/**
 * @author Matěj Kovařík
 */
public class UserServiceClient {
    private final RestTemplate restTemplate;

    /**
     * Creates a new UserServiceClient.
     *
     * @param restTemplate the RestTemplate used for HTTP communication
     */
    public UserServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Retrieves public details of a specific user.
     *
     * @param userId the ID of the user to retrieve
     * @return the user details
     */
    public UserDetailDTO getUserDetail(Long userId) {
        return restTemplate.getForObject(
                "http://user-service/api/users/{userId}",
                UserDetailDTO.class,
                userId
        );
    }

    /**
     * Retrieves internal user data (such as karma and internal ID) by username.
     * This endpoint is meant for internal microservice communication.
     *
     * @param username the Keycloak username of the user
     * @return the internal user data
     */
    public UserInternalDTO getInternalUserByUsername(String username) {
        return restTemplate.getForObject(
                "http://user-service/api/users/internal/{username}",
                UserInternalDTO.class,
                username
        );
    }
}