package fel.cvut.nss.catalog_service.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Client for calling the user service.
 */
@Component
/**
 * @author Matěj Kovařík
 */
public class UserServiceClient {
    private final RestTemplate restTemplate;

    /**
     * Creates a new user service client.
     *
     * @param restTemplate HTTP client used for remote calls
     */
    public UserServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Decreases user karma in the user service.
     *
     * @param userId user identifier
     */
    public void decreaseKarma(Long userId) {
        restTemplate.put(
                "http://user-service/api/users/{userId}/karma/decrease",
                null,
                userId
        );
    }
}
