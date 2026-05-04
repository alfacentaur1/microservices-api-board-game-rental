package fel.cvut.nss.loan_service.exception;

/**
 * @author Matěj Kovařík
 */
public class LoanNotPendingException extends RuntimeException {
  public LoanNotPendingException(Long loanId) {
    super("Loan with id " + loanId + " is not in PENDING state");
  }
}
