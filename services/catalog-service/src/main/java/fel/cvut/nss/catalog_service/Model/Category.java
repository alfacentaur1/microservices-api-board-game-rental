package fel.cvut.nss.catalog_service.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
/**
 * @author Matěj Kovařík
 */
public class Category {
    @Id @GeneratedValue
    private Long id;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String name;

    public Category(String name) {
        this.name = name;
    }


}
