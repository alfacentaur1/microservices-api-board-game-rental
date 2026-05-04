package fel.cvut.nss.loan_service.exception;

/**
 * @author Matěj Kovařík
 */
public class BoardGameNotFoundException extends RuntimeException {
    public BoardGameNotFoundException(Long boardGameId) {
        super("Board game with id " + boardGameId + " not found");
    }
}
