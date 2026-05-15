package fel.cvut.nss.catalog_service.service;

import fel.cvut.nss.catalog_service.dto.BoardGameDetailDTO;
import fel.cvut.nss.catalog_service.dto.BoardGameRequestDTO;
import fel.cvut.nss.catalog_service.dto.BoardGameSummaryDTO;
import fel.cvut.nss.catalog_service.dto.ReviewDTO;
import fel.cvut.nss.catalog_service.dto.ReviewRequestDTO;
import fel.cvut.nss.catalog_service.model.BoardGame;
import fel.cvut.nss.catalog_service.model.Category;
import fel.cvut.nss.catalog_service.model.Review;
import fel.cvut.nss.catalog_service.search.BoardGameDocument;

import java.util.List;

/**
 * Contract for catalog operations exposed to web controllers.
 */
public interface CatalogServiceInterface {

    /**
     * Creates a new category.
     *
     * @param name category name
     * @return persisted category
     */
    Category addCategory(String name);

    /**
     * Creates a new board game.
     *
     * @param dto board game payload
     * @return persisted board game
     */
    BoardGame addBoardGame(BoardGameRequestDTO dto);

    /**
     * Removes one review.
     *
     * @param reviewId review identifier
     */
    void removeReview(Long reviewId);

    /**
     * Returns detailed board game data.
     *
     * @param gameId board game identifier
     * @return board game detail payload
     */
    BoardGameDetailDTO getBoardGameDetail(Long gameId);

    /**
     * Creates a new review.
     *
     * @param dto review payload
     * @return persisted review
     */
    Review addReview(ReviewRequestDTO dto);

    /**
     * Assigns one board game to one category.
     *
     * @param boardGameId board game identifier
     * @param categoryId category identifier
     * @return updated board game
     */
    BoardGame addBoardGameToCategory(Long boardGameId, Long categoryId);

    /**
     * Searches board games by category.
     *
     * @param category category name
     * @return matching board games from search storage
     */
    List<BoardGameDocument> searchByCategory(String category);

    /**
     * Returns all board games as summaries.
     *
     * @return all board game summaries
     */
    List<BoardGameSummaryDTO> getAllBoardGames();

    /**
     * Returns all reviews.
     *
     * @return all review payloads
     */
    List<ReviewDTO> getAllReviews();
}

