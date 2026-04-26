package fel.cvut.nss.catalog_service.exception;

public class ReviewNotFoundException extends RuntimeException {
    public ReviewNotFoundException(Long message) {
        super(String.valueOf(message));
    }
}
