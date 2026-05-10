package fel.cvut.nss.loan_service.exception;

/**
 * Exception thrown when a user tries to request a board game that is already part of an active loan.
 */
public class BoardGameUnavailableException extends RuntimeException {
    public BoardGameUnavailableException(Long boardGameId) {
        super("Board game with id " + boardGameId + " is not currently available");
    }
}
