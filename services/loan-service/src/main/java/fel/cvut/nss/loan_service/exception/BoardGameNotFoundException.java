package fel.cvut.nss.loan_service.exception;

/**
 * Exception thrown when a requested board game cannot be found in the Catalog Service.
 */
public class BoardGameNotFoundException extends RuntimeException {
    public BoardGameNotFoundException(Long boardGameId) {
        super("Board game with id " + boardGameId + " not found");
    }
}
