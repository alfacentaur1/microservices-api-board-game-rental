package fel.cvut.nss.catalog_service.search;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;
import java.util.List;

/**
 * Elasticsearch document for searchable board game data.
 * Provides full-text search, filtering, and aggregation capabilities for board games.
 */
@Document(indexName = "board_games")
@Getter
@Setter
public class BoardGameDocument {
    /**
     * Unique board game identifier (mirrors database ID).
     */
    @Id
    private Long id;

    /**
     * Board game name with text analyzer for full-text search.
     */
    @Field(type = FieldType.Text, analyzer = "standard")
    private String name;

    /**
     * Manufacturer name with keyword analyzer for exact matching and filtering.
     */
    @Field(type = FieldType.Keyword)
    private String manufacturer;

    /**
     * Price for numeric range queries and sorting.
     */
    @Field(type = FieldType.Double)
    private BigDecimal price;

    /**
     * Categories as keywords for filtering and faceting.
     */
    @Field(type = FieldType.Keyword)
    private List<String> categories;
}
