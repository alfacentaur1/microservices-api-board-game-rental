package fel.cvut.nss.loan_service.dto;

import fel.cvut.nss.loan_service.model.PAYMENT_EVENT_TYPE;
import fel.cvut.nss.loan_service.model.PAYMENT_STATUS;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a payment event within a saga.
 * Used for inter-service and internal communication via Kafka.
 */
public record PaymentEventDTO(
        PAYMENT_EVENT_TYPE eventType,
        Long paymentId,
        Long loanId,
        BigDecimal price,
        PAYMENT_STATUS paymentStatus,
        LocalDateTime createdAt
) {
}