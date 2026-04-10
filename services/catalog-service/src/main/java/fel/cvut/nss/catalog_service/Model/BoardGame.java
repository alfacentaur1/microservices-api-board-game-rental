package fel.cvut.nss.catalog_service.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
public class BoardGame {
    @Id
    @GeneratedValue
    private Long id;
    private String description;
    private String manufacturer;
    private String name;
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

    //to be fetched from warehouse service
    //private List<Integer> WarehouseItemIds;

    public void addReview(Review review) {
        reviews.add(review);
        review.setBoardGame(this);
    }
}
