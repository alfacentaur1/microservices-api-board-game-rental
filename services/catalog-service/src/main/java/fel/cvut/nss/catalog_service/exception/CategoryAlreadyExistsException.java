package fel.cvut.nss.catalog_service.exception;

/**
 * Thrown when a category already exists.
 */
public class CategoryAlreadyExistsException extends RuntimeException {
    /**
     * Creates a duplicate category exception.
     *
     * @param message exception message
     */
    public CategoryAlreadyExistsException(String message) {
        super(message);
    }
}
