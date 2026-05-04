package fel.cvut.nss.catalog_service.search;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

/**
 * @author Matěj Kovařík
 */
public interface BoardGameSearchRepository
        extends ElasticsearchRepository<BoardGameDocument, Long> {

    List<BoardGameDocument> findByCategories(String category);
}
