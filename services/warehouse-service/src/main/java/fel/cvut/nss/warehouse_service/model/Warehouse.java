package fel.cvut.nss.warehouse_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Warehouse {
    public Warehouse(String name) {
        boardGameItems = new ArrayList<>();
        this.name = name;
    }


    @Id
    @GeneratedValue
    private Long id;

    @Basic(optional = false)
    @Column(name = "name", nullable = false, unique = false)
    private String name;

    @Embedded
    @Transient
    @Column(name = "address", nullable = false)
    private Address address;

    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BoardGameItem> boardGameItems;
}