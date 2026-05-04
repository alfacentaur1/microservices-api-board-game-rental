package fel.cvut.nss.catalog_service.dto;

import fel.cvut.nss.catalog_service.Model.BoardGame;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Matěj Kovařík
 */
public record BoardGameSummaryDTO(
        Long id,
        String name,
        String manufacturer,
        BigDecimal price,
        List<String> categories
) {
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