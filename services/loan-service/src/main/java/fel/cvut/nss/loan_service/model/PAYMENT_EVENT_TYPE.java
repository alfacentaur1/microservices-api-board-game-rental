package fel.cvut.nss.loan_service.model;

/**
 * Different types of events that occur during the payment saga.
 */
public enum PAYMENT_EVENT_TYPE {
    PAYMENT_INITIATED,
    /// emitted when funds are successfully reserved by the provider
    PAYMENT_AUTHORIZED,
    /// emitted when funds are successfully transferred (final success state)
    PAYMENT_CAPTURED,
    /// emitted when a payment fails due to technical errors
    PAYMENT_FAILED,
    /// emitted when a payment is declined by the provider
    PAYMENT_DECLINED
}