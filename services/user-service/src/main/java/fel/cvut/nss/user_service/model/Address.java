package fel.cvut.nss.user_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Address {
    @Id
    @GeneratedValue
    private Long id;
    private String city;
    private String country;
    private Integer postalCode;
    private String street;
    private String streetNumber;
}
