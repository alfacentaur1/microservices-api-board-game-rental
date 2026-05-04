package fel.cvut.nss.loan_service.exception;

/**
 * @author Matěj Kovařík
 */
public class BoardGameUnavailableException extends RuntimeException {
    public BoardGameUnavailableException(Long boardGameId) {
        super("Board game with id " + boardGameId + " is not currently available");
    }
}
