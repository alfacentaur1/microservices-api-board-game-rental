package fel.cvut.nss.warehouse_service.kafka;

import fel.cvut.nss.warehouse_service.dto.LoanEventDTO;
import lombok.extern.java.Log;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes loan lifecycle events and applies warehouse-side reactions.
 */
@Component
@Log
public final class LoanEventListener {

    /**
     * Handles incoming loan events from Kafka.
     *
     * @param event loan event payload
     */
    @KafkaListener(topics = "loan-events", groupId = "warehouse-service-group")
    public void handleLoanEvent(LoanEventDTO event) {
        log.info("Warehouse-service received loan event: " + event);

        switch (event.eventType()) {
            case LOAN_REQUEST_APPROVED -> {
                log.info("Reserving item for loan: " + event.loanId());
                // TODO: reserve item from warehouse for boardGameId
            }

            case LOAN_RETURNED -> {
                log.info("Marking loan item as available: " + event.loanId());
                // TODO: mark item available in warehouse for boardGameId
            }

            default -> log.warning("Unhandled event type");
        }
    }
}
