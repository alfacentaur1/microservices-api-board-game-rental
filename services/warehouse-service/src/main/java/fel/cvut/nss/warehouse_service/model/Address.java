package fel.cvut.nss.warehouse_service.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.*;


/**
 * Embeddable address value object used by warehouses.
 *
 * @author Matěj Kovařík
 */
@Getter
@Setter
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    @NotBlank
    private String city;

    @NotBlank
    private String country;

    @Min(1)
    @Max(99999)
    @NotNull
    private Integer postalCode;

    @NotBlank
    private String street;

    @NotBlank
    private String streetNumber;
}
