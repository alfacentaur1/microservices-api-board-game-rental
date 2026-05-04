package fel.cvut.nss.loan_service.exception;

/**
 * @author Matěj Kovařík
 */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long userId) {
        super("User with id " + userId + " not found");
    }

    public UserNotFoundException(String username) {
        super("User with username " + username + " not found");
    }

}
