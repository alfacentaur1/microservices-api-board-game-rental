package fel.cvut.nss.catalog_service.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for searchable board game data.
 * Contains fields necessary for full-text search, filtering, and display.
 */
public record BoardGameSearchDTO(
        Long id,
        String name,
        String manufacturer,
        BigDecimal price,
        List<String> categories
) {
}
