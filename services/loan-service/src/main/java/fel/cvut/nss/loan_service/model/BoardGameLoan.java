package fel.cvut.nss.loan_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a board game loan.
 * Tracks the lifecycle of a loan request from creation through approval, active borrowing, and return.
 */
@Entity
@Getter
@Setter
/**
 * @author Matěj Kovařík
 */
public class BoardGameLoan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long boardGameId;

    private LocalDate requestedAt;
    private LocalDate borrowedAt;
    private LocalDate dueDate;
    private LocalDate returnedAt;

    private Long paymentMethodId;

    @OneToMany(mappedBy = "boardGameLoan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payment> payments = new ArrayList<>();

    @Column(length = 500)
    private String note;

    @Enumerated(EnumType.STRING)
    private LOAN_STATUS status;

}