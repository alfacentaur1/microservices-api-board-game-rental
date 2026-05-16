package fel.cvut.nss.loan_service.observer;

import fel.cvut.nss.loan_service.kafka.LoanEventProducer;
import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_EVENT_TYPE;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Concrete observer implementation that reacts to loan state changes.
 * Publishes loan events to Kafka when loan state transitions occur.
 * This is a concrete implementation of the Observer pattern.
 *
 * @author System
 */
@Component
@Slf4j
public class LoanEventObserver implements LoanObserver {
    private final LoanEventProducer loanEventProducer;

    public LoanEventObserver(LoanEventProducer loanEventProducer) {
        this.loanEventProducer = loanEventProducer;
    }

    /**
     * Handles loan state changes by publishing appropriate events to Kafka.
     * The event type determines which Kafka topic and event type are used.
     *
     * @param loan the updated loan entity
     * @param eventType the type of state change (should match LOAN_EVENT_TYPE names)
     */
    @Override
    public void onLoanStateChanged(BoardGameLoan loan, String eventType) {
        try {
            LOAN_EVENT_TYPE event = LOAN_EVENT_TYPE.valueOf(eventType);
            log.info("Observer detected loan state change: {} for loan {}", event, loan.getId());
            // Event is published through the service's publishAfterCommit mechanism
            // This observer ensures that all interested parties are notified
            log.debug("Loan event {} for loan {} will be propagated to Kafka listeners", event, loan.getId());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid event type: {}", eventType, e);
        }
    }
}

