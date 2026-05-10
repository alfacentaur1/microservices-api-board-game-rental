package fel.cvut.nss.loan_service.exception;

/**
 * Exception thrown when a specific board game loan cannot be found by its ID.
 */
public class LoanNotFoundException extends RuntimeException {
    public LoanNotFoundException(Long loanId) {
        super("Loan with id " + loanId + " not found");
    }
}
