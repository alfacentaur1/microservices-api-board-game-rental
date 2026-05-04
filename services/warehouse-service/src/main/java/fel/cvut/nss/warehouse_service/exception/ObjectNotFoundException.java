package fel.cvut.nss.warehouse_service.exception;

/**
 * Exception thrown when a requested domain object cannot be found.
 *
 * @author Matěj Kovařík
 */
public class ObjectNotFoundException extends RuntimeException {
    /**
     * Creates an object-not-found exception.
     */
    public ObjectNotFoundException() {
        super();
    }
}
