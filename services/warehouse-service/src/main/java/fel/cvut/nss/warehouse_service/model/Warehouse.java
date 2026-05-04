package fel.cvut.nss.warehouse_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Warehouse store its boardGameItems and it is located in address.
 *
 * @author Matěj Kovařík
 */
@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Warehouse {
    /**
     * Creates a warehouse with an empty board game item list.
     *
     * @param name warehouse name
     */
    public Warehouse(@NonNull String name) {
        boardGameItems = new ArrayList<>();
        this.name = name;
    }

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Basic(optional = false)
    @Column(name = "name", nullable = false, unique = false)
    @NotBlank
    private String name;

    @Embedded
    @Transient
    @Column(name = "address", nullable = false)
    private Address address;

    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BoardGameItem> boardGameItems = new ArrayList<>();

    /**
     * Adds a board game item to this warehouse.
     *
     * @param boardGameItem item to add
     */
    public void addBoardGameItem(BoardGameItem boardGameItem) {
        boardGameItems.add(boardGameItem);
    }
}
