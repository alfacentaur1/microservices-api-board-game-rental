package fel.cvut.nss.catalog_service.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * @author Matěj Kovařík
 */
public record CategoryDTO(
        @NotBlank(message = "Category name cannot be empty")
        String name
) {}