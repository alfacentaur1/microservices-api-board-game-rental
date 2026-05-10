package fel.cvut.nss.loan_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a payment method stored in the system.
 * Maps a {@link PAYMENT_TYPE} to a specific {@link PAYMENT_PROVIDER}.
 */
@Entity
@Getter
@Setter
public class PaymentMethod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private PAYMENT_PROVIDER provider;

    @Enumerated(EnumType.STRING)
    private PAYMENT_TYPE type;
    
    @OneToMany(mappedBy = "paymentMethod")
    private List<Payment> payments = new ArrayList<>();
}