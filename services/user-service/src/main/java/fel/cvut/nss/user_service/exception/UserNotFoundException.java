package fel.cvut.nss.user_service.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long message) {
        super(message);
    }
}
