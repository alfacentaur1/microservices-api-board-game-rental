package fel.cvut.nss.catalog_service.dto;

import fel.cvut.nss.catalog_service.Model.Review;

/**
 * @author Matěj Kovařík
 */
public record ReviewDTO(
        Long id,
        String comment,
        Integer value,
        Long authorId
) {
    public static ReviewDTO fromEntity(Review review) {
        return new ReviewDTO(
                review.getId(),
                review.getComment(),
                review.getValue(),
                review.getUserId()
        );
    }
}