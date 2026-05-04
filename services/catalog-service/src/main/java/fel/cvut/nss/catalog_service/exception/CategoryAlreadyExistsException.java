package fel.cvut.nss.catalog_service.exception;

/**
 * @author Matěj Kovařík
 */
public class CategoryAlreadyExistsException extends RuntimeException {
    public CategoryAlreadyExistsException(String message) {
        super(message);
    }
}
