package fel.cvut.nss.loan_service.exception;

/**
 * @author Matěj Kovařík
 */
public class LoanNotBorrowedException extends RuntimeException {
    public LoanNotBorrowedException(Long loanId) {
        super("Loan with id " + loanId + " was not borrowed");
    }
}
