package fel.cvut.nss.loan_service.exception;

public class BoardGameNotFoundException extends RuntimeException {
    public BoardGameNotFoundException(Long boardGameId) {
        super("Board game with id " + boardGameId + " not found");
    }
}
