package fel.cvut.nss.catalog_service.exception;

/**
 * @author Matěj Kovařík
 */
public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(String message) {
        super(message);
    }
}
