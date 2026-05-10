package fel.cvut.nss.loan_service.client;

import fel.cvut.nss.loan_service.dto.BoardGameDetailDTO;
import fel.cvut.nss.loan_service.dto.CatalogBoardGameDetailResponseDTO;
import fel.cvut.nss.loan_service.exception.BoardGameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Client for communicating with the Catalog Service.
 * Provides methods for retrieving board game details and validating their existence.
 */
@Component
/**
 * @author Matěj Kovařík
 */
public class CatalogServiceClient {
    private final RestTemplate restTemplate;

    /**
     * Creates a new CatalogServiceClient.
     *
     * @param restTemplate the RestTemplate used for HTTP communication
     */
    public CatalogServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Validates whether a board game exists in the catalog.
     * 
     * @param boardGameId the ID of the board game to validate
     * @throws BoardGameNotFoundException if the board game is not found
     */
    public void validateBoardGameExists(Long boardGameId) {
        getBoardGameDetail(boardGameId);
    }

    /**
     * Retrieves detailed information about a specific board game from the catalog.
     *
     * @param boardGameId the ID of the board game to retrieve
     * @return the detailed board game data
     * @throws BoardGameNotFoundException if the board game is not found
     */
    public BoardGameDetailDTO getBoardGameDetail(Long boardGameId) {
        CatalogBoardGameDetailResponseDTO response = restTemplate.getForObject(
                "http://catalog-service/api/catalog/board-games/{boardGameId}",
                CatalogBoardGameDetailResponseDTO.class,
                boardGameId
        );

        if (response == null || response.data() == null) {
            throw new BoardGameNotFoundException(boardGameId);
        }

        return response.data();
    }
}