package fel.cvut.nss.warehouse_service.model;

/**
 * Event types emitted by the loan service.
 *
 * @author Matěj Kovařík
 */
public enum LOAN_EVENT_TYPE {
    LOAN_REQUEST_CREATED,
    LOAN_REQUEST_REJECTED,
    LOAN_REQUEST_APPROVED,
    LOAN_RETURNED
}
