package fel.cvut.nss.catalog_service.dto;

public record BoardGameItemDTO(
        Long id,
        Integer serialNumber,
        String boardGameState
) {
}