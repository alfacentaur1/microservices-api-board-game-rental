package fel.cvut.nss.catalog_service.dto;

import fel.cvut.nss.catalog_service.model.BoardGame;
import fel.cvut.nss.catalog_service.model.Category;
import java.math.BigDecimal;
import java.util.List;

/**
 * Response payload for a board game with category names.
 */
public record BoardGameResponseDTO(
        Long id,
        String name,
        String description,
        String manufacturer,
        BigDecimal price,
        List<String> categoryNames
) {
    /**
     * Creates a DTO from a board game entity.
     *
     * @param game board game entity
     * @return mapped DTO
     */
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