package fel.cvut.nss.loan_service.exception;

/**
 * Exception thrown when attempting to return a loan that is not in the IN_BORROW status.
 */
public class LoanNotBorrowedException extends RuntimeException {
    public LoanNotBorrowedException(Long loanId) {
        super("Loan with id " + loanId + " was not borrowed");
    }
}
