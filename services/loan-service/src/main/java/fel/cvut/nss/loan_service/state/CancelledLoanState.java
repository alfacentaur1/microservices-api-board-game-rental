package fel.cvut.nss.loan_service.state;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import lombok.extern.slf4j.Slf4j;

/**
 * Concrete state representing a CANCELLED loan.
 * A loan enters this state when:
 * - Payment capture fails after approval
 * - Payment is declined during the saga process
 * This is a terminal state - no transitions are possible from here.
 *
 * @author System
 */
@Slf4j
public class CancelledLoanState implements LoanState {

    @Override
    public boolean canTransitionTo(LOAN_STATUS targetStatus) {
        // CANCELLED is a terminal state - no transitions allowed
        return false;
    }

    @Override
    public void onEnter(BoardGameLoan loan) {
        log.info("Loan {} entered CANCELLED state - payment capture failed or was declined", loan.getId());
    }

    @Override
    public void onExit(BoardGameLoan loan) {
        log.warn("Attempting to exit CANCELLED state for loan {} - this should not happen", loan.getId());
    }

    @Override
    public LOAN_STATUS getStatus() {
        return LOAN_STATUS.CANCELLED;
    }

    @Override
    public String getDescription() {
        return "Loan has been cancelled due to failed or declined payment (terminal state)";
    }
}

