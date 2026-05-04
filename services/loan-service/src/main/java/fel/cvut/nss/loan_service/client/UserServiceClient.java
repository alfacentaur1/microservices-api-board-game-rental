package fel.cvut.nss.loan_service.client;

import fel.cvut.nss.loan_service.dto.UserDetailDTO;
import fel.cvut.nss.loan_service.dto.UserInternalDTO;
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

    public UserDetailDTO getUserDetail(Long userId) {
        return restTemplate.getForObject(
                "http://user-service/api/users/{userId}",
                UserDetailDTO.class,
                userId
        );
    }

    public UserInternalDTO getInternalUserByUsername(String username) {
        return restTemplate.getForObject(
                "http://user-service/api/users/internal/{username}",
                UserInternalDTO.class,
                username
        );
    }
}
