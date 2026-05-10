package fel.cvut.nss.catalog_service.exception;

/**
 * Thrown when a board game cannot be found.
 */
public class BoardGameNotFoundException extends RuntimeException {
    /**
     * Creates a not-found exception for the given board game id.
     *
     * @param message board game identifier
     */
    public BoardGameNotFoundException(Long message) {
        super(String.valueOf(message));
    }
}
