package fel.cvut.nss.warehouse_service.client;

import fel.cvut.nss.warehouse_service.dto.BoardGameCategoryRequestDTO;
import fel.cvut.nss.warehouse_service.exception.ObjectNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Client for retrieving board game category data from the catalog service.
 *
 * @author Matěj Kovařík
 */
@Component
public final class CatalogServiceClient {
    private final RestTemplate restTemplate;

    /**
     * Creates a catalog service client.
     *
     * @param restTemplate HTTP client used for service communication
     */
    public CatalogServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Returns a catalog board game category by identifier.
     *
     * @param boardGameCategoryId catalog board game category identifier
     * @return retrieved category data
     * @throws ObjectNotFoundException when the catalog service returns no category
     */
    public BoardGameCategoryRequestDTO getCategory(Long boardGameCategoryId) {
        BoardGameCategoryRequestDTO category = restTemplate.getForObject(
                "http://catalog-service/api/catalog/board-games/{gameId}",
                BoardGameCategoryRequestDTO.class,
                boardGameCategoryId
        );
        if (category == null) throw new ObjectNotFoundException();
        return category;
    }
}
