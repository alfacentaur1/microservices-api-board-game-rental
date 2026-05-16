package fel.cvut.nss.catalog_service.template;

import fel.cvut.nss.catalog_service.model.BoardGame;
import fel.cvut.nss.catalog_service.search.BoardGameDocument;
import fel.cvut.nss.catalog_service.search.BoardGameSearchRepository;
import lombok.extern.java.Log;

/**
 * Template method for synchronizing board game data with Elasticsearch.
 * The workflow is fixed here, while subclasses only provide document mapping.
 */
@Log
public abstract class AbstractBoardGameSearchSyncTemplate {
    protected final BoardGameSearchRepository boardGameSearchRepository;

    /**
     * Creates a synchronization template.
     *
     * @param boardGameSearchRepository Elasticsearch repository used for persistence
     */
    protected AbstractBoardGameSearchSyncTemplate(BoardGameSearchRepository boardGameSearchRepository) {
        this.boardGameSearchRepository = boardGameSearchRepository;
    }

    /**
     * Runs the fixed synchronization workflow.
     *
     * @param boardGame board game entity to synchronize
     */
    public final void sync(BoardGame boardGame) {
        try {
            boardGameSearchRepository.save(createDocument(boardGame));
        } catch (Exception e) {
            log.warning("Failed to sync board game to Elasticsearch, id=" + boardGame.getId() + ": " + e.getMessage());
        }
    }

    /**
     * Creates the Elasticsearch document for the given board game.
     *
     * @param boardGame board game entity to map
     * @return Elasticsearch document ready for persistence
     */
    protected abstract BoardGameDocument createDocument(BoardGame boardGame);
}

