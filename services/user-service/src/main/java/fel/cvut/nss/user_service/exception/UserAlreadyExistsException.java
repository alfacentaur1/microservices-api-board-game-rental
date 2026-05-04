package fel.cvut.nss.user_service.exception;

/**
 * @author Matěj Kovařík
 */
public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
