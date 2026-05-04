package fel.cvut.nss.loan_service.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
/**
 * @author Matěj Kovařík
 */
public class CatalogServiceClient {
    private final RestTemplate restTemplate;

    public CatalogServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void validateBoardGameExists(Long boardGameId) {
        restTemplate.getForObject(
                "http://catalog-service/api/catalog/board-games/{boardGameId}",
                Object.class,
                boardGameId
        );
    }
}
