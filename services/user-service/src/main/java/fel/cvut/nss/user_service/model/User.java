package fel.cvut.nss.user_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue
    private Long id;

    private String email;
    private Integer karma;
    private String phoneNumber;
    private String username;

    @Enumerated(EnumType.STRING)
    private USER_ROLE userRole;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id", referencedColumnName = "id")
    private Address address;

    //to be fetched from loan service
    //private List<Integer> BoardGameLoanIds;

    //to be fetched from catalog service
    //private List<Integer> ReviewIds;
}
