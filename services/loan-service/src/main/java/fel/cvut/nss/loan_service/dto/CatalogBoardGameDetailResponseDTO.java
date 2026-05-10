package fel.cvut.nss.loan_service.dto;

/**
 * The wrapper response from the Catalog Service.
 * Matches the JSON structure returned by the catalog API which wraps data in a "data" field.
 *
 * @param data the detailed board game information contained within the response
 */
public record CatalogBoardGameDetailResponseDTO(
        BoardGameDetailDTO data
) {
}