package fel.cvut.nss.catalog_service.search;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

/**
 * Search repository for board game documents.
 * Provides comprehensive search, filtering, and aggregation queries on Elasticsearch.
 */
public interface BoardGameSearchRepository
        extends ElasticsearchRepository<BoardGameDocument, Long> {

    /**
     * Finds board games that belong to the given category.
     *
     * @param category category name
     * @return matching board game documents
     */
    List<BoardGameDocument> findByCategories(String category);

    /**
     * Finds board games by name using full-text search.
     *
     * @param name board game name (supports partial matches)
     * @return matching board game documents
     */
    List<BoardGameDocument> findByNameContainingIgnoreCase(String name);

    /**
     * Finds board games by manufacturer (exact match).
     *
     * @param manufacturer manufacturer name
     * @return matching board game documents
     */
    List<BoardGameDocument> findByManufacturer(String manufacturer);

    /**
     * Finds board games within a price range.
     *
     * @param minPrice minimum price (inclusive)
     * @param maxPrice maximum price (inclusive)
     * @return matching board game documents
     */
    List<BoardGameDocument> findByPriceBetween(java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice);
}
