package fel.cvut.nss.catalog_service.dto;

import fel.cvut.nss.catalog_service.model.BoardGame;
import java.math.BigDecimal;
import java.util.List;

/**
 * Detailed board game view including reviews and warehouse stock.
 */
public record BoardGameDetailDTO(
        Long id,
        String name,
        String description,
        String manufacturer,
        BigDecimal price,
        List<String> categories,
        List<ReviewDTO> reviews,
        List<BoardGameItemDTO> warehouseItems
) {
    /**
     * Creates a detailed DTO from a board game entity.
     *
     * @param game board game entity
     * @param warehouseItems warehouse stock items
     * @return mapped detailed DTO
     */
    public static BoardGameDetailDTO fromEntity(BoardGame game, List<BoardGameItemDTO> warehouseItems) {
        return new BoardGameDetailDTO(
                game.getId(),
                game.getName(),
                game.getDescription(),
                game.getManufacturer(),
                game.getPrice(),
                game.getCategories().stream()
                        .map(c -> c.getName())
                        .toList(),
                game.getReviews().stream()
                        .map(ReviewDTO::fromEntity)
                        .toList(),
                warehouseItems
        );
    }
}