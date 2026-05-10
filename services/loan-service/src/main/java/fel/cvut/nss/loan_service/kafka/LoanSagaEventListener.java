package fel.cvut.nss.loan_service.kafka;

import fel.cvut.nss.loan_service.dto.LoanEventDTO;
import fel.cvut.nss.loan_service.model.LOAN_EVENT_TYPE;
import fel.cvut.nss.loan_service.saga.PaymentSagaProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka listener that reacts to loan events to trigger the appropriate saga process.
 */
@Component
@Slf4j
public class LoanSagaEventListener {
    private final PaymentSagaProcessor paymentSagaProcessor;

    /**
     * Creates a new LoanSagaEventListener.
     *
     * @param paymentSagaProcessor the saga processor that handles payment coordination
     */
    public LoanSagaEventListener(PaymentSagaProcessor paymentSagaProcessor) {
        this.paymentSagaProcessor = paymentSagaProcessor;
    }

    /**
     * Listens for loan events and starts the payment saga when a loan is approved.
     * The process is wrapped in a try-catch block to ensure that an unexpected
     * error during payment processing doesn't crash the listener thread.
     *
     * @param event the received loan event DTO
     */
    @KafkaListener(
            topics = "${loan-service.kafka.loan-topic}",
            groupId = "payment-saga-group"
    )
    public void handleLoanRequestEvent(LoanEventDTO event) {
        if (event.eventType() != LOAN_EVENT_TYPE.LOAN_REQUEST_APPROVED) {
            return;
        }

        log.info("Async saga started for approved loan {}", event.loanId());
        try {
            paymentSagaProcessor.processPayment(event.loanId(), event.dailyPrice());
        } catch (Exception e) {
            log.error("Failed to process payment saga for loan {}: {}", event.loanId(), e.getMessage(), e);
        }
    }
}