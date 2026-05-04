package fel.cvut.nss.user_service.exception;

/**
 * @author Matěj Kovařík
 */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long id) {
        // Convert the Long ID to a String error message
        super("User with ID " + id + " was not found.");
    }

    public UserNotFoundException(String username) {
        super("User with username " + username + " was not found.");
    }
}