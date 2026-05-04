package fel.cvut.nss.warehouse_service.exception;

/**
 * Exception thrown when a board game item already exists.
 *
 * @author Matěj Kovařík
 */
public class ItemAlreadyExistsException extends RuntimeException {
    /**
     * Creates an item-already-exists exception.
     */
    public ItemAlreadyExistsException() {
        super();
    }
}
