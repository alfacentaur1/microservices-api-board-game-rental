package fel.cvut.nss.catalog_service.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class Review {
    @Id
    @GeneratedValue
    private Long id;
    private String comment;
    private Integer createdAt;
    private Integer value;

    //to be fetched from user service
    //private Integer userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_game_id")
    private BoardGame boardGame;
}
