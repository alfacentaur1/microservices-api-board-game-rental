package fel.cvut.nss.catalog_service.dto;

public record ReviewRequestDTO(
        String comment,
        Integer value,
        Long userId,
        Long boardGameId
) {}