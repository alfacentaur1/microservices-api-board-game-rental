package fel.cvut.nss.catalog_service.dto;

import org.antlr.v4.runtime.misc.NotNull;

public record CategoryDTO(
        @NotNull
        String name
) {
}
