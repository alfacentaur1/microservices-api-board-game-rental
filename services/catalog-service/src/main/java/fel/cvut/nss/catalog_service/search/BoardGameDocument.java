package fel.cvut.nss.catalog_service.search;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.math.BigDecimal;
import java.util.List;

@Document(indexName = "board_games")
@Getter
@Setter
/**
 * Elasticsearch document for searchable board game data.
 */
public class BoardGameDocument {
    @Id
    private Long id;
    private String name;
    private String manufacturer;
    private BigDecimal price;
    private List<String> categories;
}
