package fel.cvut.nss.catalog_service.dto;

import fel.cvut.nss.catalog_service.model.Review;

/**
 * Review response payload.
 */
public record ReviewDTO(
        Long id,
        String comment,
        Integer value,
        Long authorId
) {
    /**
     * Creates a review DTO from a review entity.
     *
     * @param review review entity
     * @return mapped review DTO
     */
    public static ReviewDTO fromEntity(Review review) {
        return new ReviewDTO(
                review.getId(),
                review.getComment(),
                review.getValue(),
                review.getUserId()
        );
    }
}