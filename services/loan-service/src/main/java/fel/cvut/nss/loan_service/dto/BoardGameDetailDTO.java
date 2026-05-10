package fel.cvut.nss.loan_service.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Detailed information about a board game.
 * Used for receiving board game details from the Catalog Service.
 */
public record BoardGameDetailDTO(
    Long id,
    String name,
    String description,
    String manufacturer,
    BigDecimal price,
    List<String> categories,
    List<Object> warehouseItems
) {
}