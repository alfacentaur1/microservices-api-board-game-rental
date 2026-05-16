package fel.cvut.nss.loan_service.state;

import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Manager for loan state transitions.
 * Provides factory methods to create appropriate state objects and validates state transitions.
 * This is part of the State pattern implementation.
 *
 * @author System
 */
@Component
@Slf4j
public class LoanStateManager {
    private final Map<LOAN_STATUS, LoanState> stateCache = new HashMap<>();

    public LoanStateManager() {
        // Initialize all states
        stateCache.put(LOAN_STATUS.PENDING, new PendingLoanState());
        stateCache.put(LOAN_STATUS.APPROVED, new ApprovedLoanState());
        stateCache.put(LOAN_STATUS.IN_BORROW, new InBorrowLoanState());
        stateCache.put(LOAN_STATUS.RETURNED, new ReturnedLoanState());
        stateCache.put(LOAN_STATUS.REJECTED, new RejectedLoanState());
        stateCache.put(LOAN_STATUS.CANCELLED, new CancelledLoanState());
    }

    /**
     * Gets the appropriate state object for a given loan status.
     *
     * @param status the loan status
     * @return the corresponding LoanState instance
     * @throws IllegalArgumentException if status is unknown
     */
    public LoanState getState(LOAN_STATUS status) {
        LoanState state = stateCache.get(status);
        if (state == null) {
            throw new IllegalArgumentException("Unknown loan status: " + status);
        }
        return state;
    }

    /**
     * Checks if a transition from current status to target status is valid.
     *
     * @param currentStatus the current loan status
     * @param targetStatus the desired target status
     * @return true if transition is allowed, false otherwise
     */
    public boolean isValidTransition(LOAN_STATUS currentStatus, LOAN_STATUS targetStatus) {
        if (currentStatus == targetStatus) {
            return false; // Cannot transition to same state
        }
        LoanState currentState = getState(currentStatus);
        return currentState.canTransitionTo(targetStatus);
    }

    /**
     * Validates and logs a state transition.
     *
     * @param loanId the loan ID for logging
     * @param currentStatus the current status
     * @param targetStatus the target status
     * @return true if transition is valid
     */
    public boolean validateTransition(Long loanId, LOAN_STATUS currentStatus, LOAN_STATUS targetStatus) {
        if (!isValidTransition(currentStatus, targetStatus)) {
            log.warn("Invalid state transition for loan {}: {} -> {}", loanId, currentStatus, targetStatus);
            return false;
        }
        log.info("Valid state transition for loan {}: {} -> {}", loanId, currentStatus, targetStatus);
        return true;
    }
}

