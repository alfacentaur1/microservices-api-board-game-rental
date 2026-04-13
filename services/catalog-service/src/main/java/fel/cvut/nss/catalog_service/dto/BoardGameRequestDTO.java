package fel.cvut.nss.catalog_service.dto;

import fel.cvut.nss.catalog_service.Model.BoardGame;
import fel.cvut.nss.catalog_service.Model.Category;

import java.math.BigDecimal;
import java.util.List;

public record BoardGameRequestDTO(
        String name,
        String description,
        String manufacturer,
        BigDecimal price,
        List<Long> categoryIds
) {

}
