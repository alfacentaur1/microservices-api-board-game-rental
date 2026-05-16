package fel.cvut.nss.loan_service.state;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import lombok.extern.slf4j.Slf4j;

/**
 * Concrete state representing a RETURNED loan.
 * A loan enters this state when the user returns the board game.
 * This is a terminal state - no transitions are possible from here.
 *
 * @author System
 */
@Slf4j
public class ReturnedLoanState implements LoanState {

    @Override
    public boolean canTransitionTo(LOAN_STATUS targetStatus) {
        // RETURNED is a terminal state - no transitions allowed
        return false;
    }

    @Override
    public void onEnter(BoardGameLoan loan) {
        log.info("Loan {} entered RETURNED state - board game has been returned", loan.getId());
    }

    @Override
    public void onExit(BoardGameLoan loan) {
        log.warn("Attempting to exit RETURNED state for loan {} - this should not happen", loan.getId());
    }

    @Override
    public LOAN_STATUS getStatus() {
        return LOAN_STATUS.RETURNED;
    }

    @Override
    public String getDescription() {
        return "Board game has been returned by the user (terminal state)";
    }
}

