package fel.cvut.nss.catalog_service.exception;

/**
 * @author Matěj Kovařík
 */
public class BoardGameNotFoundException extends RuntimeException {
    public BoardGameNotFoundException(Long message) {
        super(String.valueOf(message));
    }
}
