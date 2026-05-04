package fel.cvut.nss.catalog_service.dto;

/**
 * @author Matěj Kovařík
 */
public record BoardGameItemDTO(
        Long id,
        Integer serialNumber,
        String boardGameState
) {
}