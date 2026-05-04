package fel.cvut.nss.loan_service.kafka;

import fel.cvut.nss.loan_service.dto.LoanEventDTO;
import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_EVENT_TYPE;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * @author Matěj Kovařík
 */
@Component
@Slf4j
public class LoanEventProducer {
    private final KafkaTemplate<String, LoanEventDTO> kafkaTemplate;
    private final String topicName;

    public LoanEventProducer(KafkaTemplate<String, LoanEventDTO> kafkaTemplate, @Value("${loan-service.kafka.topic}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    /**
     * Publishes a loan event to Kafka topic for other services to consume.
     * Creates LoanEventDTO with current timestamp and sends it to the configured topic.
     */
    public void publish(LOAN_EVENT_TYPE eventType, BoardGameLoan loan) {
        LoanEventDTO event = new LoanEventDTO(
                eventType,
                loan.getId(),
                loan.getUserId(),
                loan.getBoardGameId(),
                loan.getStatus(),
                loan.getDueDate(),
                loan.getReturnedAt(),
                LocalDateTime.now()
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
}
