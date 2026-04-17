package fel.cvut.nss.warehouse_service.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    //@Id
    //@GeneratedValue
    //private Long id;

    private String city;
    private String country;
    private int postalCode;
    private String street;
    private String streetNumber;
}
