package fel.cvut.nss.catalog_service.exception;

/**
 * Thrown when a category cannot be found.
 */
public class CategoryNotFoundException extends RuntimeException {
    /**
     * Creates a not-found exception for the given category message.
     *
     * @param message exception message
     */
    public CategoryNotFoundException(String message) {
        super(message);
    }
}
