package fel.cvut.nss.loan_service.model;

/**
 * Different types of events that can occur in the lifecycle of a loan.
 * Used for inter-service communication via Kafka.
 */
public enum LOAN_EVENT_TYPE {
    LOAN_REQUEST_CREATED,
    LOAN_REQUEST_REJECTED,
    LOAN_REQUEST_APPROVED,
    LOAN_RETURNED
}