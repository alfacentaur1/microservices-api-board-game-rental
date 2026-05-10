package fel.cvut.nss.loan_service.exception;

/**
 * Exception thrown when a user attempts to request a loan but their karma score
 * is below the required minimum threshold.
 */
public class UserKarmaTooLowException extends RuntimeException {
    public UserKarmaTooLowException(Integer karma) {
        super("User karma (" + karma + ") is too low to borrow a board game");
    }
}
