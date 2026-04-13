package fel.cvut.nss.user_service.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long id) {
        // Convert the Long ID to a String error message
        super("User with ID " + id + " was not found.");
    }
}