package fel.cvut.nss.loan_service.state;

import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;

/**
 * State interface for loan lifecycle states.
 * Defines behavior that varies based on the current state of a loan.
 * Implements the State pattern to encapsulate state-specific logic.
 *
 * @author System
 */
public interface LoanState {
    /**
     * Transitions the loan to another state.
     * The valid targets depend on the current state.
     *
     * @param loan the loan entity
     * @param targetStatus the target status to transition to
     * @return true if the transition is valid, false otherwise
     */
    boolean canTransitionTo(LOAN_STATUS targetStatus);

    /**
     * Handles the entry into this state.
     *
     * @param loan the loan entity
     */
    void onEnter(BoardGameLoan loan);

    /**
     * Handles the exit from this state.
     *
     * @param loan the loan entity
     */
    void onExit(BoardGameLoan loan);

    /**
     * Gets the status associated with this state.
     *
     * @return the LOAN_STATUS enum value
     */
    LOAN_STATUS getStatus();

    /**
     * Describes the current state for logging purposes.
     *
     * @return a string description of this state
     */
    String getDescription();
}

