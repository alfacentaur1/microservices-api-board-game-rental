package fel.cvut.nss.user_service.client;

import fel.cvut.nss.user_service.dto.LoanDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Component
/**
 * @author Matěj Kovařík
 */
public class LoanServiceClient {
    private final RestTemplate restTemplate;

    public LoanServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<LoanDTO> getLoansForUser(Long userId) {
        try {
            LoanDTO[] loans = restTemplate.getForObject(
                    "http://loan-service/api/loans/users/{userId}",
                    LoanDTO[].class,
                    userId
            );
            return loans != null ? Arrays.asList(loans) : List.of();
        } catch (Exception e) {
            return List.of();
        }
    }
}