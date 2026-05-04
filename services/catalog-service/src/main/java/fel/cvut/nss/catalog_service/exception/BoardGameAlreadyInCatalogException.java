package fel.cvut.nss.catalog_service.exception;

/**
 * @author Matěj Kovařík
 */
public class BoardGameAlreadyInCatalogException extends RuntimeException {
    public BoardGameAlreadyInCatalogException(String message) {
        super(message);
    }
}
