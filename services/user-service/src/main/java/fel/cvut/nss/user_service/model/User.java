package fel.cvut.nss.user_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "users")
/**
 * Persistent user profile stored by the user service.
 */
public class User {
    @Id
    @GeneratedValue
    private Long id;

    @Email
    @NotBlank
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank
    @Size(min = 3)
    @Column(unique = true, nullable = false)
    private String username;

    @PositiveOrZero
    private Integer karma;
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private USER_ROLE userRole;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id", referencedColumnName = "id")
    private Address address;

    @ElementCollection
    @CollectionTable(name = "user_board_game_loans", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "loan_id")
    private List<Integer> boardGameLoanIds = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "user_reviews", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "review_id")
    private List<Integer> reviewIds = new ArrayList<>();
}
