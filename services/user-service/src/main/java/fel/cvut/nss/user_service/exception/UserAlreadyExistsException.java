package fel.cvut.nss.user_service.exception;

/**
 * Thrown when a user with the same identity already exists.
 */
public class UserAlreadyExistsException extends RuntimeException {
    /**
     * Creates a duplicate-user exception.
     *
     * @param message exception message
     */
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
