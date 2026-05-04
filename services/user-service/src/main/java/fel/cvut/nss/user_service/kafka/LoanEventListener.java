package fel.cvut.nss.user_service.kafka;

import fel.cvut.nss.user_service.dto.LoanEventDTO;
import fel.cvut.nss.user_service.model.LOAN_EVENT_TYPE;
import fel.cvut.nss.user_service.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * @author Matěj Kovařík
 */
@Component
@Slf4j
public class LoanEventListener {
    private final UserService userService;

    public LoanEventListener(UserService userService) {
        this.userService = userService;
    }

    /**
     * Handles loan events from Kafka, specifically updating user karma based on loan returns.
     * - Increases karma (+5) for timely returns
     * - Decreases karma (-5) for late returns
     */
    @KafkaListener(topics = "loan-events", groupId = "user-service-group")
    public void handleLoanEvent(LoanEventDTO event) {
        log.info("User-service received loan event: {}", event);

        // returned -> update karma

        if (event.eventType() == LOAN_EVENT_TYPE.LOAN_RETURNED && event.returnedAt() != null) {

            try {
                if (event.returnedAt().isBefore(event.dueDate()) || event.returnedAt().isEqual(event.dueDate())) {
                    // returned on time or earlier
                    log.info("Game returned on time (returned: {}, due: {}) - increasing karma", event.returnedAt(), event.dueDate());
                    userService.increaseKarma(event.userId());

                } else {
                    // returned late
                    log.info("Game returned late (returned: {}, due: {}) - decreasing karma", event.returnedAt(), event.dueDate());
                    userService.decreaseKarma(event.userId());
                }
            } catch (Exception ex) {
                log.error("Failed to process LOAN_RETURNED event for user {}",
                        event.userId(), ex);
            }
        }
    }
}
