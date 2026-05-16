package fel.cvut.nss.loan_service.state;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import lombok.extern.slf4j.Slf4j;

/**
 * Concrete state representing a PENDING loan.
 * A loan enters this state immediately after creation and awaits approval or rejection.
 *
 * @author System
 */
@Slf4j
public class PendingLoanState implements LoanState {

    @Override
    public boolean canTransitionTo(LOAN_STATUS targetStatus) {
        // From PENDING, we can only transition to APPROVED or REJECTED
        return targetStatus == LOAN_STATUS.APPROVED || targetStatus == LOAN_STATUS.REJECTED;
    }

    @Override
    public void onEnter(BoardGameLoan loan) {
        log.info("Loan {} entered PENDING state - awaiting approval or rejection", loan.getId());
    }

    @Override
    public void onExit(BoardGameLoan loan) {
        log.info("Loan {} exiting PENDING state", loan.getId());
    }

    @Override
    public LOAN_STATUS getStatus() {
        return LOAN_STATUS.PENDING;
    }

    @Override
    public String getDescription() {
        return "Loan is pending approval by administrator";
    }
}

