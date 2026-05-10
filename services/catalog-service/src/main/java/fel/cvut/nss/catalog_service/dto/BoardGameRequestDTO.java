package fel.cvut.nss.catalog_service.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Request payload for creating a new board game.
 */
public record BoardGameRequestDTO(
        @NotBlank(message = "Game name is required")
        @Size(max = 255)
        String name,

        @NotBlank(message = "Description is required")
        String description,

        @NotBlank(message = "Manufacturer is required")
        String manufacturer,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be a positive number")
        BigDecimal price,

        @NotEmpty(message = "The game must belong to at least one category")
        List<Long> categoryIds
) {}