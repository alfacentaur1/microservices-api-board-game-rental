package fel.cvut.nss.loan_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Entity representing a payment transaction related to a board game loan.
 */
@Entity
@Getter
@Setter
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private BoardGameLoan boardGameLoan;

    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private PAYMENT_STATUS paymentStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    private PaymentMethod paymentMethod;


}