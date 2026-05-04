package fel.cvut.nss.catalog_service.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
/**
 * @author Matěj Kovařík
 */
public class UserServiceClient {
    private final RestTemplate restTemplate;

    public UserServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void decreaseKarma(Long userId) {
        restTemplate.put(
                "http://user-service/api/users/{userId}/karma/decrease",
                null,
                userId
        );
    }
}
