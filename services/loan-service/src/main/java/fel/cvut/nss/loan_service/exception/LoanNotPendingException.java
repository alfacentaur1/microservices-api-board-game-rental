package fel.cvut.nss.loan_service.exception;

/**
 * Exception thrown when attempting to approve or reject a loan that is no longer in the PENDING status.
 */
public class LoanNotPendingException extends RuntimeException {
  public LoanNotPendingException(Long loanId) {
    super("Loan with id " + loanId + " is not in PENDING state");
  }
}
