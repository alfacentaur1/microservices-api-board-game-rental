package fel.cvut.nss.user_service.exception;

public class UserUsernameNotFoundException extends RuntimeException {
    public UserUsernameNotFoundException(String message) {
        super(message);
    }
}
