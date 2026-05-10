package fel.cvut.nss.loan_service.kafka;

import fel.cvut.nss.loan_service.dto.PaymentEventDTO;
import fel.cvut.nss.loan_service.model.PAYMENT_EVENT_TYPE;
import fel.cvut.nss.loan_service.model.Payment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;

/**
 * Producer responsible for publishing payment-related events to Kafka.
 */
@Component
@Slf4j
public class PaymentEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topicName;

    /**
     * Creates a new PaymentEventProducer.
     *
     * @param kafkaTemplate Kafka template for sending messages
     * @param topicName     the target topic name for payment events
     */
    public PaymentEventProducer(KafkaTemplate<String, Object> kafkaTemplate, @Value("${loan-service.kafka.payment-topic}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    /**
     * Publishes a payment event to Kafka topic.
     * Creates PaymentEventDTO with current timestamp and sends it to the configured topic.
     *
     * @param eventType the type of payment event
     * @param payment   the payment entity related to the event
     */
    private void publish(PAYMENT_EVENT_TYPE eventType, Payment payment) {
        PaymentEventDTO event = new PaymentEventDTO(
                eventType,
                payment.getId(),
                payment.getBoardGameLoan().getId(),
                payment.getPrice(),
                payment.getPaymentStatus(),
                LocalDateTime.now()
        );

        log.info("Publishing payment event {} for payment {} and loan {}",
                eventType, payment.getId(), payment.getBoardGameLoan().getId());

        try {
            kafkaTemplate.send(topicName, String.valueOf(payment.getBoardGameLoan().getId()), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish payment event {} for payment {} and loan {}: {}",
                                    eventType, payment.getId(), payment.getBoardGameLoan().getId(), ex.getMessage(), ex);
                        } else {
                            log.info("Published payment event {} for payment {} and loan {}",
                                    eventType, payment.getId(), payment.getBoardGameLoan().getId());
                        }
                    });
        } catch (Exception e) {
            log.error("Unexpected error while sending Kafka payment event {} for payment {} and loan {}: {}",
                    eventType, payment.getId(), payment.getBoardGameLoan().getId(), e.getMessage(), e);
        }
    }

    /**
     * Publishes a payment event after the current database transaction has been successfully committed.
     * If no transaction is active, it publishes the event immediately.
     *
     * @param eventType the type of payment event
     * @param payment   the payment entity related to the event
     */
    public void publishAfterCommit(PAYMENT_EVENT_TYPE eventType, Payment payment) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publish(eventType, payment);
                }
            });
        } else {
            publish(eventType, payment);
        }
    }
}