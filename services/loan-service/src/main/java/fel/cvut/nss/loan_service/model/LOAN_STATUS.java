package fel.cvut.nss.loan_service.model;

/**
 * Represents the various lifecycle states of a board game loan.
 */
public enum LOAN_STATUS {
    PENDING,
    IN_BORROW,
    RETURNED,
    /// loan request was rejected by an admin
    REJECTED,
    /// loan request was approved by an admin, pending payment capture
    APPROVED,
    /// loan was cancelled (due to a declined or failed payment during the saga)
    CANCELLED
}