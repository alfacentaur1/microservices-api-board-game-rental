package fel.cvut.nss.warehouse_service.exception;

/**
 * Exception thrown when a warehouse already exists.
 *
 * @author Matěj Kovařík
 */
public class WarehouseAlreadyExistsException extends RuntimeException {
    /**
     * Creates a warehouse-already-exists exception.
     */
    public WarehouseAlreadyExistsException() {
        super();
    }
}
