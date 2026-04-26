package fel.cvut.nss.catalog_service.exception;

public class BoardGameNotFoundException extends RuntimeException {
    public BoardGameNotFoundException(Long message) {
        super(String.valueOf(message));
    }
}
