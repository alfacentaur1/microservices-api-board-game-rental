package fel.cvut.nss.loan_service.state;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import lombok.extern.slf4j.Slf4j;

/**
 * Concrete state representing an APPROVED loan.
 * A loan enters this state after administrator approval, waiting for payment capture.
 * If payment succeeds, transitions to IN_BORROW. If fails, transitions to CANCELLED.
 *
 * @author System
 */
@Slf4j
public class ApprovedLoanState implements LoanState {

    @Override
    public boolean canTransitionTo(LOAN_STATUS targetStatus) {
        // From APPROVED, we can transition to IN_BORROW or CANCELLED (failed payment)
        return targetStatus == LOAN_STATUS.IN_BORROW || targetStatus == LOAN_STATUS.CANCELLED;
    }

    @Override
    public void onEnter(BoardGameLoan loan) {
        log.info("Loan {} entered APPROVED state - payment capture initiated", loan.getId());
    }

    @Override
    public void onExit(BoardGameLoan loan) {
        log.info("Loan {} exiting APPROVED state", loan.getId());
    }

    @Override
    public LOAN_STATUS getStatus() {
        return LOAN_STATUS.APPROVED;
    }

    @Override
    public String getDescription() {
        return "Loan is approved and waiting for payment capture";
    }
}

