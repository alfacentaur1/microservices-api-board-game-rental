package fel.cvut.nss.catalog_service.dto;

import fel.cvut.nss.catalog_service.Model.BoardGame;
import fel.cvut.nss.catalog_service.Model.Category;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author Matěj Kovařík
 */
public record BoardGameResponseDTO(
        Long id,
        String name,
        String description,
        String manufacturer,
        BigDecimal price,
        List<String> categoryNames
) {
    public static BoardGameResponseDTO fromEntity(BoardGame game) {
        return new BoardGameResponseDTO(
                game.getId(),
                game.getName(),
                game.getDescription(),
                game.getManufacturer(),
                game.getPrice(),
                game.getCategories().stream()
                        .map(Category::getName)
                        .toList()
        );
    }
}