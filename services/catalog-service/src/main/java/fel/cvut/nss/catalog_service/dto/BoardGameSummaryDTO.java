package fel.cvut.nss.catalog_service.dto;

import fel.cvut.nss.catalog_service.model.BoardGame;

import java.math.BigDecimal;
import java.util.List;

/**
 * Summary view of a board game used in list endpoints.
 */
public record BoardGameSummaryDTO(
        Long id,
        String name,
        String manufacturer,
        BigDecimal price,
        List<String> categories
) {
    /**
     * Creates a summary DTO from a board game entity.
     *
     * @param game board game entity
     * @return mapped summary DTO
     */
    public static BoardGameSummaryDTO fromEntity(BoardGame game) {
        return new BoardGameSummaryDTO(
                game.getId(),
                game.getName(),
                game.getManufacturer(),
                game.getPrice(),
                game.getCategories().stream()
                        .map(c -> c.getName())
                        .toList()
        );
    }
}