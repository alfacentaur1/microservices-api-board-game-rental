package fel.cvut.nss.warehouse_service.model;


import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing one physical board game item stored in a warehouse.
 *
 * @author Matěj Kovařík
 */
@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class BoardGameItem {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private BOARD_GAME_STATE boardGameState;

    private Integer serialNumber;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.DETACH, CascadeType.REFRESH})
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;


    private Long catalogGameId;
    private Long loanGameId;
}
