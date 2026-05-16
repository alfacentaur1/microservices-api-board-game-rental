package fel.cvut.nss.loan_service.state;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import lombok.extern.slf4j.Slf4j;

/**
 * Concrete state representing a REJECTED loan.
 * A loan enters this state when the administrator rejects a pending loan request.
 * This is a terminal state - no transitions are possible from here.
 *
 * @author System
 */
@Slf4j
public class RejectedLoanState implements LoanState {

    @Override
    public boolean canTransitionTo(LOAN_STATUS targetStatus) {
        // REJECTED is a terminal state - no transitions allowed
        return false;
    }

    @Override
    public void onEnter(BoardGameLoan loan) {
        log.info("Loan {} entered REJECTED state - administrator rejected the loan request", loan.getId());
    }

    @Override
    public void onExit(BoardGameLoan loan) {
        log.warn("Attempting to exit REJECTED state for loan {} - this should not happen", loan.getId());
    }

    @Override
    public LOAN_STATUS getStatus() {
        return LOAN_STATUS.REJECTED;
    }

    @Override
    public String getDescription() {
        return "Loan request has been rejected by administrator (terminal state)";
    }
}

