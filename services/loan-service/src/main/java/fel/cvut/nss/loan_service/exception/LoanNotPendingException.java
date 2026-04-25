package fel.cvut.nss.loan_service.exception;

public class LoanNotPendingException extends RuntimeException {
    public LoanNotPendingException(Long loanId) {
        super("Loan with id " + loanId + " is not in PENDING state");
    }
}
