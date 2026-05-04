package fel.cvut.nss.loan_service.exception;

/**
 * @author Matěj Kovařík
 */
public class LoanNotFoundException extends RuntimeException {
    public LoanNotFoundException(Long loanId) {
        super("Loan with id " + loanId + " not found");
    }
}
