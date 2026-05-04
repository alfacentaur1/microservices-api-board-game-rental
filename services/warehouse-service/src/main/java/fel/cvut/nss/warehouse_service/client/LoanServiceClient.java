package fel.cvut.nss.warehouse_service.client;

import fel.cvut.nss.warehouse_service.dto.BoardGameLoanRequestDTO;
import fel.cvut.nss.warehouse_service.exception.ObjectNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Client for retrieving board game loan data from the loan service.
 *
 * @author Matěj Kovařík
 */
@Component
public final class LoanServiceClient {
    private final RestTemplate restTemplate;

    /**
     * Creates a loan service client.
     *
     * @param restTemplate HTTP client used for service communication
     */
    public LoanServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Returns a board game loan by identifier.
     *
     * @param boardGameLoanId board game loan identifier
     * @return retrieved loan data
     * @throws ObjectNotFoundException when the loan service returns no loan
     */
    public BoardGameLoanRequestDTO getBoardGameLoan(Long boardGameLoanId) {
        BoardGameLoanRequestDTO loan = restTemplate.getForObject(
                "http://loan-service/api/loans/{loanId}/return",
                BoardGameLoanRequestDTO.class,
                boardGameLoanId
        );
        if (loan == null) throw new ObjectNotFoundException();
        return loan;
    }
}
