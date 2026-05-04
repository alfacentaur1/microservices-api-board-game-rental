package fel.cvut.nss.catalog_service.client;

import fel.cvut.nss.catalog_service.dto.BoardGameItemDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Component
/**
 * @author Matěj Kovařík
 */
public class WarehouseServiceClient {
    private final RestTemplate restTemplate;

    public WarehouseServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<BoardGameItemDTO> getItemsForGame(Long boardGameId) {
        BoardGameItemDTO[] items = restTemplate.getForObject(
                "http://warehouse-service/api/warehouse/board-games/{boardGameId}/items",
                BoardGameItemDTO[].class,
                boardGameId
        );
        return items != null ? Arrays.asList(items) : List.of();
    }
}