package fel.cvut.nss.catalog_service.client;

import fel.cvut.nss.catalog_service.dto.BoardGameItemDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

/**
 * Client for retrieving warehouse stock data.
 */
@Component
/**
 * @author Matěj Kovařík
 */
public class WarehouseServiceClient {
    private final RestTemplate restTemplate;

    /**
     * Creates a new warehouse service client.
     *
     * @param restTemplate HTTP client used for remote calls
     */
    public WarehouseServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Returns warehouse items for a specific board game.
     *
     * @param boardGameId board game identifier
     * @return list of warehouse items, or an empty list when the remote call returns nothing
     */
    public List<BoardGameItemDTO> getItemsForGame(Long boardGameId) {
        BoardGameItemDTO[] items = restTemplate.getForObject(
                "http://warehouse-service/api/warehouse/board-games/{boardGameId}/items",
                BoardGameItemDTO[].class,
                boardGameId
        );
        return items != null ? Arrays.asList(items) : List.of();
    }
}