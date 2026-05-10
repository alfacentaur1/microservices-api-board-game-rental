package fel.cvut.nss.catalog_service.dto;

/**
 * Warehouse item information for a board game copy.
 */
public record BoardGameItemDTO(
        Long id,
        Integer serialNumber,
        String boardGameState
) {
}