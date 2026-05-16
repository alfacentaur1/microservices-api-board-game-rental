package fel.cvut.nss.loan_service.state;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDate;

/**
 * Concrete state representing an IN_BORROW loan.
 * A loan enters this state after successful payment capture.
 * The only valid transition is to RETURNED when the user returns the board game.
 *
 * @author System
 */
@Slf4j
public class InBorrowLoanState implements LoanState {

    @Override
    public boolean canTransitionTo(LOAN_STATUS targetStatus) {
        // From IN_BORROW, we can only transition to RETURNED
        return targetStatus == LOAN_STATUS.RETURNED;
    }

    @Override
    public void onEnter(BoardGameLoan loan) {
        // Set the borrowedAt date when entering this state
        if (loan.getBorrowedAt() == null) {
            loan.setBorrowedAt(LocalDate.now());
        }
        log.info("Loan {} entered IN_BORROW state - user is borrowing the board game until {}",
                 loan.getId(), loan.getDueDate());
    }

    @Override
    public void onExit(BoardGameLoan loan) {
        log.info("Loan {} exiting IN_BORROW state", loan.getId());
    }

    @Override
    public LOAN_STATUS getStatus() {
        return LOAN_STATUS.IN_BORROW;
    }

    @Override
    public String getDescription() {
        return "Board game is currently on loan to the user";
    }
}

