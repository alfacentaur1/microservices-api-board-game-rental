package fel.cvut.nss.user_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
/**
 * Postal address attached to a user profile.
 */
public class Address {
    @Id
    @GeneratedValue
    private Long id;
    @NotBlank
    private String city;
    @NotBlank
    private String country;
    @NotNull
    private Integer postalCode;
    @NotBlank
    private String street;
    @NotBlank
    private String streetNumber;
}
