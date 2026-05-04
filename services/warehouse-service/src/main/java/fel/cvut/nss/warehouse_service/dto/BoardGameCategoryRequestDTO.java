package fel.cvut.nss.warehouse_service.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Catalog service data describing a board game category.
 *
 * @param id category identifier
 * @param name category name
 * @param description category description
 * @param manufacturer board game manufacturer
 * @param price current price of the board game
 * @param categoryNames names of categories assigned to the board game
 *
 * @author Matěj Kovařík
 */
public record BoardGameCategoryRequestDTO(
        Long id,
        String name,
        String description,
        String manufacturer,
        BigDecimal price,
        List<String> categoryNames
) {

}
