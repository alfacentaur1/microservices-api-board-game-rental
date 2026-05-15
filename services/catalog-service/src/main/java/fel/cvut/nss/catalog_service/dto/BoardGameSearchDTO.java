package fel.cvut.nss.catalog_service.dto;

import java.util.List;

public record BoardGameSearchDTO(
        Long id,
        String name,
        List<String> categories
) {
}
