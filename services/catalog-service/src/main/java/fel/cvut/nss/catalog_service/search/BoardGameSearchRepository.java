package fel.cvut.nss.catalog_service.search;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

/**
 * Search repository for board game documents.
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
}
