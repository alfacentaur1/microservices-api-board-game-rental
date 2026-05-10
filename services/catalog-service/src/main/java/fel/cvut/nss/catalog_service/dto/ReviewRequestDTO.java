package fel.cvut.nss.catalog_service.dto;

import jakarta.validation.constraints.*;

/**
 * Request payload for creating a review.
 */
public record ReviewRequestDTO(
        @NotBlank(message = "Comment cannot be empty")
        String comment,

        @NotNull(message = "Rating is required")
        @Min(value = 1, message = "Minimum rating is 1")
        @Max(value = 5, message = "Maximum rating is 5")
        Integer value,

        @NotNull(message = "User ID is required")
        Long userId,

        @NotNull(message = "Board game ID is required")
        Long boardGameId
) {}