package fel.cvut.nss.loan_service.kafka;

import fel.cvut.nss.loan_service.dto.LoanEventDTO;
import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_EVENT_TYPE;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Producer responsible for publishing loan-related events to Kafka.
 */
@Component
@Slf4j
public class LoanEventProducer {
    private final KafkaTemplate<String, LoanEventDTO> kafkaTemplate;
    private final String topicName;

    /**
     * Creates a new LoanEventProducer.
     *
     * @param kafkaTemplate Kafka template for sending messages
     * @param topicName     the topic name configured in application properties
     */
    public LoanEventProducer(KafkaTemplate<String, LoanEventDTO> kafkaTemplate, @Value("${loan-service.kafka.loan-topic}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    /**
     * Publishes a loan event to Kafka topic for other services to consume.
     * Creates LoanEventDTO with current timestamp and sends it to the configured topic.
     *
     * @param eventType  the type of loan event
     * @param loan       the loan entity related to the event
     * @param dailyPrice the daily price of the board game (optional, mainly for APPROVED events)
     */
    private void publish(LOAN_EVENT_TYPE eventType, BoardGameLoan loan, BigDecimal dailyPrice) {
        LoanEventDTO event = new LoanEventDTO(
                eventType,
                loan.getId(),
                loan.getUserId(),
                loan.getBoardGameId(),
                loan.getStatus(),
                loan.getDueDate(),
                loan.getReturnedAt(),
                LocalDateTime.now(),
                dailyPrice
        );

        log.info("Publishing event {} for loan {}", eventType, loan.getId());

        try {
            kafkaTemplate.send(topicName, String.valueOf(loan.getId()), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish loan event {} for loan {}: {}",
                                    eventType, loan.getId(), ex.getMessage(), ex);
                        } else {
                            log.info("Published loan event {} for loan {}", eventType, loan.getId());
                        }
                    });
        } catch (Exception e) {
            log.error("Unexpected error while sending Kafka event {} for loan {}: {}",
                    eventType, loan.getId(), e.getMessage(), e);
        }
    }

    /**
     * Publishes a loan event after the current database transaction has been successfully committed.
     * If no transaction is active, it publishes the event immediately.
     *
     * @param eventType  the type of loan event
     * @param loan       the loan entity related to the event
     * @param dailyPrice the daily price of the board game (optional)
     */
    public void publishAfterCommit(LOAN_EVENT_TYPE eventType, BoardGameLoan loan, BigDecimal dailyPrice) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publish(eventType, loan, dailyPrice);
                }
            });
        } else {
            publish(eventType, loan, dailyPrice);
        }
    }
}