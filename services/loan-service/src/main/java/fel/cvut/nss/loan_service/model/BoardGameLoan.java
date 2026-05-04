package fel.cvut.nss.loan_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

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

    @Column(length = 500)
    private String note;

    @Enumerated(EnumType.STRING)
    private LOAN_STATUS status;

}
