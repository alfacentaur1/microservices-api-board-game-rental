package fel.cvut.nss.user_service.exception;

/**
 * Thrown when a requested user cannot be found.
 */
public class UserNotFoundException extends RuntimeException {
    /**
     * Creates a not-found exception for the given user id.
     *
     * @param id missing user identifier
     */
    public UserNotFoundException(Long id) {
        super("User with ID " + id + " was not found.");
    }
}