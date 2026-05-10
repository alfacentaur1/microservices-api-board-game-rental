package fel.cvut.nss.catalog_service.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for creating a category.
 */
public record CategoryDTO(
        @NotBlank(message = "Category name cannot be empty")
        String name
) {}