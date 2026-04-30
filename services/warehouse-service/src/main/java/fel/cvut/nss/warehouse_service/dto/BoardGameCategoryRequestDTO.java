package fel.cvut.nss.warehouse_service.dto;

import java.math.BigDecimal;
import java.util.List;

public record BoardGameCategoryRequestDTO(
        Long id,
        String name,
        String description,
        String manufacturer,
        BigDecimal price,
        List<String> categoryNames
) {

}