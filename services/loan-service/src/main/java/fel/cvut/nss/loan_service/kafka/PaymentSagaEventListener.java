package fel.cvut.nss.loan_service.kafka;

import fel.cvut.nss.loan_service.dto.PaymentEventDTO;
import fel.cvut.nss.loan_service.exception.LoanNotFoundException;
import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import fel.cvut.nss.loan_service.model.PAYMENT_EVENT_TYPE;
import fel.cvut.nss.loan_service.repository.BoardGameLoanRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Kafka listener that reacts to payment events to finalize the loan status.
 */
@Component
@Slf4j
public class PaymentSagaEventListener {
    private final BoardGameLoanRepository boardGameLoanRepository;

    /**
     * Creates a new PaymentSagaEventListener.
     *
     * @param boardGameLoanRepository repository for loan entities
     */
    public PaymentSagaEventListener(BoardGameLoanRepository boardGameLoanRepository) {
        this.boardGameLoanRepository = boardGameLoanRepository;
    }

    /**
     * Listens for payment events and updates the loan status accordingly.
     * If payment is captured, the loan becomes active (IN_BORROW).
     * If payment fails or is declined, the loan is cancelled.
     *
     * @param event the received payment event DTO
     */
    @Transactional
    @KafkaListener(
            topics = "${loan-service.kafka.payment-topic}",
            groupId = "loan-service-group"
    )
    public void handlePaymentEvent(PaymentEventDTO event) {
        if (event.eventType() != PAYMENT_EVENT_TYPE.PAYMENT_CAPTURED
                && event.eventType() != PAYMENT_EVENT_TYPE.PAYMENT_FAILED
                && event.eventType() != PAYMENT_EVENT_TYPE.PAYMENT_DECLINED) {
            return;
        }

        BoardGameLoan loan = boardGameLoanRepository.findById(event.loanId())
                .orElseThrow(() -> new LoanNotFoundException(event.loanId()));

        if (event.eventType() == PAYMENT_EVENT_TYPE.PAYMENT_CAPTURED) {
            loan.setStatus(LOAN_STATUS.IN_BORROW);
            loan.setBorrowedAt(LocalDate.now());
            log.info("Loan {} payment captured, setting status to IN_BORROW", loan.getId());
        }

        if (event.eventType() == PAYMENT_EVENT_TYPE.PAYMENT_FAILED || event.eventType() == PAYMENT_EVENT_TYPE.PAYMENT_DECLINED) {
            loan.setStatus(LOAN_STATUS.CANCELLED);
            log.info("Loan {} payment failed or declined, setting status to CANCELLED", loan.getId());
        }

        boardGameLoanRepository.save(loan);
    }
}
