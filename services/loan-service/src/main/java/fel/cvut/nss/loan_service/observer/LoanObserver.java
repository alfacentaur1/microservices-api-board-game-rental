package fel.cvut.nss.loan_service.observer;

import fel.cvut.nss.loan_service.model.BoardGameLoan;

/**
 * Observer interface for handling loan lifecycle events.
 * Implements the Observer pattern to decouple event-driven logic from the loan service.
 *
 * @author System
 */
public interface LoanObserver {
    /**
     * Called when a loan enters a new state.
     *
     * @param loan the updated loan entity
     * @param eventType the type of state change that occurred
     */
    void onLoanStateChanged(BoardGameLoan loan, String eventType);
}

