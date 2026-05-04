package fel.cvut.nss.catalog_service.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.*;

@Entity
@Getter
@Setter
/**
 * @author Matěj Kovařík
 */
public class BoardGame {
    @Id @GeneratedValue
    private Long id;

    @NotBlank
    private String description;

    @NotBlank
    private String manufacturer;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String name;

    @NotNull @Positive
    private BigDecimal price;

    @ManyToMany
    @JoinTable(
            name = "board_game_category",
            joinColumns = @JoinColumn(name = "board_game_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Category> categories = new HashSet<>();

    @OneToMany(mappedBy = "boardGame", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "board_game_warehouse_items",
            joinColumns = @JoinColumn(name = "board_game_id")
    )
    @Column(name = "warehouse_item_id")
    private Set<Integer> warehouseItemIds = new HashSet<>();

    public void addReview(Review review) {
        reviews.add(review);
        review.setBoardGame(this);
    }

}
