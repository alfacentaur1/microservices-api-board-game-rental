package fel.cvut.nss.loan_service.exception;

public class LoanNotBorrowedException extends RuntimeException {
    public LoanNotBorrowedException(Long loanId) {
        super("Loan with id " + loanId + " was not borrowed");
    }
}
