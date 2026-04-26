package fel.cvut.nss.catalog_service.exception;

public class BoardGameAlreadyInCatalogException extends RuntimeException {
    public BoardGameAlreadyInCatalogException(String message) {
        super(message);
    }
}
