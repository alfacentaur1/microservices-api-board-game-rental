package fel.cvut.nss.catalog_service.exception;

/**
 * Thrown when a review cannot be found.
 */
public class ReviewNotFoundException extends RuntimeException {
    /**
     * Creates a not-found exception for the given review id.
     *
     * @param message review identifier
     */
    public ReviewNotFoundException(Long message) {
        super(String.valueOf(message));
    }
}
