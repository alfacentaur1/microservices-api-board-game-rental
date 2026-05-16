package fel.cvut.nss.catalog_service.service;

import fel.cvut.nss.catalog_service.model.BoardGame;
import fel.cvut.nss.catalog_service.model.Category;
import fel.cvut.nss.catalog_service.search.BoardGameDocument;
import fel.cvut.nss.catalog_service.search.BoardGameSearchRepository;
import fel.cvut.nss.catalog_service.template.AbstractBoardGameSearchSyncTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Maps board game entities to Elasticsearch documents and applies the shared sync template.
 */
@Service
public class BoardGameSearchSyncService extends AbstractBoardGameSearchSyncTemplate {

    /**
     * Creates a new synchronization service.
     *
     * @param boardGameSearchRepository Elasticsearch repository used for persistence
     */
    public BoardGameSearchSyncService(BoardGameSearchRepository boardGameSearchRepository) {
        super(boardGameSearchRepository);
    }

    @Override
    protected BoardGameDocument createDocument(BoardGame boardGame) {
        BoardGameDocument doc = new BoardGameDocument();
        doc.setId(boardGame.getId());
        doc.setName(boardGame.getName());
        doc.setManufacturer(boardGame.getManufacturer());
        doc.setPrice(boardGame.getPrice());
        doc.setCategories(toCategoryNames(boardGame));
        return doc;
    }

    /**
     * Converts categories into a plain list of names for search indexing.
     *
     * @param boardGame board game entity
     * @return category names or an empty list when the game has no categories
     */
    private List<String> toCategoryNames(BoardGame boardGame) {
        if (boardGame.getCategories() == null) {
            return List.of();
        }
        return boardGame.getCategories().stream()
                .map(Category::getName)
                .toList();
    }
}

