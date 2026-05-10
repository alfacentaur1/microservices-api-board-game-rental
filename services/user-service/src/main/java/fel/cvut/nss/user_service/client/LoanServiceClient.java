package fel.cvut.nss.user_service.client;

import fel.cvut.nss.user_service.dto.LoanDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Component
/**
 * Client for retrieving loan data from the loan service.
 */
public class LoanServiceClient {
    private final RestTemplate restTemplate;

    /**
     * Creates a new loan service client.
     *
     * @param restTemplate HTTP client used for remote calls
     */
    public LoanServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Loads all loans for the given user.
     *
     * @param userId user identifier
     * @return list of loans, or an empty list when the remote call fails
     */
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