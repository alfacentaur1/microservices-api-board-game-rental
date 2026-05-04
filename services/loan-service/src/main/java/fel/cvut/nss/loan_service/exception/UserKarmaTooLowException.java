package fel.cvut.nss.loan_service.exception;

/**
 * @author Matěj Kovařík
 */
public class UserKarmaTooLowException extends RuntimeException{
    public UserKarmaTooLowException(Integer karma) {
        super("User has not enough karma (" + karma + ") to create a loan request");
    }
}
