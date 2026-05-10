package fel.cvut.nss.loan_service.saga;

import fel.cvut.nss.loan_service.exception.LoanNotFoundException;
import fel.cvut.nss.loan_service.exception.PaymentMethodNotFoundException;
import fel.cvut.nss.loan_service.kafka.PaymentEventProducer;
import fel.cvut.nss.loan_service.model.*;
import fel.cvut.nss.loan_service.repository.BoardGameLoanRepository;
import fel.cvut.nss.loan_service.repository.PaymentMethodRepository;
import fel.cvut.nss.loan_service.repository.PaymentRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

/**
 * Saga processor responsible for orchestrating the payment process asynchronously.
 * <p>
 * This processor listens to the approved loan events and coordinates with the payment
 * provider (currently simulated) to authorize and capture the payment. Depending on
 * the payment result, it publishes further events (CAPTURED, DECLINED, FAILED)
 * to finalize the loan.
 * </p>
 */
@Component
public class PaymentSagaProcessor {
    private final PaymentRepository paymentRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentEventProducer paymentEventProducer;
    private final BoardGameLoanRepository boardGameLoanRepository;

    /**
     * Creates a new PaymentSagaProcessor.
     *
     * @param paymentRepository       repository for payment entities
     * @param paymentMethodRepository repository for payment method entities
     * @param paymentEventProducer    producer to send payment events to Kafka
     * @param boardGameLoanRepository repository for loan entities
     */
    public PaymentSagaProcessor(PaymentRepository paymentRepository, PaymentMethodRepository paymentMethodRepository,
                                PaymentEventProducer paymentEventProducer,
                                BoardGameLoanRepository boardGameLoanRepository) {
        this.paymentRepository = paymentRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.paymentEventProducer = paymentEventProducer;
        this.boardGameLoanRepository = boardGameLoanRepository;
    }

    /**
     * Processes a payment for a given loan ID asynchronously as part of the saga.
     * <p>
     * 1. Validates the loan is in {@link LOAN_STATUS#APPROVED} status.<br>
     * 2. Creates a pending payment record.<br>
     * 3. Publishes a PAYMENT_INITIATED event.<br>
     * 4. Simulates a call to a payment provider.<br>
     * 5. Updates the payment status and publishes the final result (CAPTURED, DECLINED, or FAILED).
     * </p>
     *
     * @param loanId     The ID of the approved loan.
     * @param dailyPrice The daily price of the board game, passed directly from the event to avoid synchronous dependencies.
     */
    @Transactional
    public void processPayment(Long loanId, BigDecimal dailyPrice) {
        BoardGameLoan loan =  boardGameLoanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));

        if (loan.getStatus() != LOAN_STATUS.APPROVED) {
            return;
        }

        BigDecimal totalPrice = calculateLoanPrice(loan, dailyPrice);

        PaymentMethod paymentMethod = paymentMethodRepository.findById(loan.getPaymentMethodId())
                .orElseThrow(() -> new PaymentMethodNotFoundException(loan.getPaymentMethodId()));

        Payment payment = new Payment();
        payment.setBoardGameLoan(loan);
        payment.setPrice(totalPrice);
        payment.setPaymentStatus(PAYMENT_STATUS.UNPAID);
        payment.setPaymentMethod(paymentMethod);
        paymentMethod.getPayments().add(payment);
        loan.getPayments().add(payment);

        /// saving payment explicitly here to generate its ID before publishing the INITIATED event
        /// even though CascadeType.ALL exists on the loan, the ID generation for the new payment
        /// wouldn't happen until the transaction commits (or flushes) later on
        payment = paymentRepository.save(payment);

        paymentEventProducer.publishAfterCommit(PAYMENT_EVENT_TYPE.PAYMENT_INITIATED, payment);

        /// a simulation of the external payment provider
        PAYMENT_EVENT_TYPE providerResult = simulateProvider();

        if (providerResult == PAYMENT_EVENT_TYPE.PAYMENT_CAPTURED) {
            payment.setPaymentStatus(PAYMENT_STATUS.PAID);
            paymentEventProducer.publishAfterCommit(PAYMENT_EVENT_TYPE.PAYMENT_AUTHORIZED, payment);
        } else if (providerResult == PAYMENT_EVENT_TYPE.PAYMENT_DECLINED) {
            payment.setPaymentStatus(PAYMENT_STATUS.DECLINED);
        } else {
            payment.setPaymentStatus(PAYMENT_STATUS.FAILED);
        }

        /// the payment is part of the loan (saving the loan = save the payment)
        boardGameLoanRepository.save(loan);
        paymentEventProducer.publishAfterCommit(providerResult, payment);
    }

    /**
     * Calculates the total price of the loan based on the daily price and duration.
     *
     * @param loan       the board game loan entity
     * @param dailyPrice the daily rental price
     * @return the calculated total price
     */
    private BigDecimal calculateLoanPrice(BoardGameLoan loan, BigDecimal dailyPrice) {
        long days = Math.max(1, ChronoUnit.DAYS.between(
                loan.getRequestedAt(),
                loan.getDueDate()
        ));

        /// dailyPrice passed directly from the event
        return dailyPrice != null ? dailyPrice.multiply(BigDecimal.valueOf(days)) : BigDecimal.ZERO;
    }

    /**
     * Simulates an external payment provider processing the payment.
     * Randomly returns CAPTURED (70%), DECLINED (15%), or FAILED (15%).
     *
     * @return The outcome of the simulated payment.
     */
    private PAYMENT_EVENT_TYPE simulateProvider() {
        double random = Math.random();

        if (random < 0.70) {
            return PAYMENT_EVENT_TYPE.PAYMENT_CAPTURED;
        }

        if (random < 0.85) {
            return PAYMENT_EVENT_TYPE.PAYMENT_DECLINED;
        }

        return PAYMENT_EVENT_TYPE.PAYMENT_FAILED;
    }
}