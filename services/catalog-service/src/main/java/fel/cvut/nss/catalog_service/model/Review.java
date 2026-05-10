package fel.cvut.nss.catalog_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
/**
 * Review entity linked to a board game.
 */
public class Review {
    @Id @GeneratedValue
    private Long id;

    @NotBlank
    private String comment;

    private Integer createdAt;

    @NotNull @Min(1) @Max(5)
    @Column(name = "review_value")
    private Integer value;

    @NotNull
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_game_id")
    private BoardGame boardGame;

}
