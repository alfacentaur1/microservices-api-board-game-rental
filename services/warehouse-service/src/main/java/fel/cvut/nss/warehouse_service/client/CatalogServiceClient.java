package fel.cvut.nss.warehouse_service.client;

import fel.cvut.nss.warehouse_service.dto.BoardGameCategoryRequestDTO;
import fel.cvut.nss.warehouse_service.exception.ObjectNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class CatalogServiceClient {
    private final RestTemplate restTemplate;

    public CatalogServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public BoardGameCategoryRequestDTO getCategory(Long boardGameCategoryId) {
        BoardGameCategoryRequestDTO category = restTemplate.getForObject(
                "http://warehouse-service/api/catalog/board-games/{gameId}",
                BoardGameCategoryRequestDTO.class,
                boardGameCategoryId
        );
        if (category == null) throw new ObjectNotFoundException();
        return category;
    }
}
