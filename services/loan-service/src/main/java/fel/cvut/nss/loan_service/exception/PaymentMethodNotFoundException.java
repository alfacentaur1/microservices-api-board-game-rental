package fel.cvut.nss.loan_service.exception;

/**
 * Exception thrown when a selected payment method cannot be found in the database.
 */
public class PaymentMethodNotFoundException extends RuntimeException {
    public PaymentMethodNotFoundException(Long id) {
        super("Payment method with id " + id + " not found");
    }
}
