package fel.cvut.nss.catalog_service.exception;

/**
 * Thrown when a board game already exists in the catalog.
 */
public class BoardGameAlreadyInCatalogException extends RuntimeException {
    /**
     * Creates a duplicate board game exception.
     *
     * @param message exception message
     */
    public BoardGameAlreadyInCatalogException(String message) {
        super(message);
    }
}
