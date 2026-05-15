package fel.cvut.nss.catalog_service.controller;

import fel.cvut.nss.catalog_service.model.BoardGame;
import fel.cvut.nss.catalog_service.model.Category;
import fel.cvut.nss.catalog_service.model.Review;
import fel.cvut.nss.catalog_service.dto.*;
import fel.cvut.nss.catalog_service.response.ResponseWrapper;
import fel.cvut.nss.catalog_service.search.BoardGameDocument;
import fel.cvut.nss.catalog_service.service.CatalogServiceInterface;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalog")
/**
 * @author Matěj Kovařík
 */
public class CatalogController {

    private final CatalogServiceInterface catalogService;

    /**
     * Creates a new catalog controller.
     *
     * @param catalogService service used for catalog operations
     */
    public CatalogController(CatalogServiceInterface catalogService) {
        this.catalogService = catalogService;
    }

    /**
     * Creates a new category.
     *
     * @param dto category data
     * @return HTTP 201 with the created category
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/categories")
    public ResponseEntity<Map<String, Object>> addNewCategory(@Valid @RequestBody CategoryDTO dto) {
        Category createdCategory = catalogService.addCategory(dto.name());

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(createdCategory);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    /**
     * Creates a new board game in the catalog.
     *
     * @param dto board game data
     * @return HTTP 201 with the created board game response
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/board-games")
    public ResponseEntity<Map<String, Object>> addBoardGame(@Valid @RequestBody BoardGameRequestDTO dto) {
        BoardGame savedGame = catalogService.addBoardGame(dto);
        BoardGameResponseDTO responseData = BoardGameResponseDTO.fromEntity(savedGame);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

            /**
             * Removes a review from the catalog.
             *
             * @param reviewId identifier of the review to remove
             * @return HTTP 200 when the review is removed successfully
             */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Map<String, Object>> removeReview(@PathVariable Long reviewId) {
        catalogService.removeReview(reviewId);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return ResponseEntity.ok(wrapper.getResponse());
    }

    /**
     * Returns detailed information about a board game.
     *
     * @param gameId identifier of the board game
     * @return HTTP 200 with the board game detail payload
     */
    @GetMapping("/board-games/{gameId}")
    public ResponseEntity<Map<String, Object>> getBoardGameDetail(@PathVariable Long gameId) {
        BoardGameDetailDTO detail = catalogService.getBoardGameDetail(gameId);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(detail);

        return ResponseEntity.ok(wrapper.getResponse());
    }

    /**
     * Creates a new review for a board game.
     *
     * @param dto review data
     * @return HTTP 201 with the created review
     */
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/reviews")
    public ResponseEntity<Map<String, Object>> addReview(@Valid @RequestBody ReviewRequestDTO dto) {
        Review review = catalogService.addReview(dto);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(review);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    /**
     * Adds a board game to a category.
     *
     * @param boardGameId identifier of the board game
     * @param categoryId identifier of the category
     * @return HTTP 200 with the updated board game response
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/board-games/{boardGameId}/categories/{categoryId}")
    public ResponseEntity<Map<String, Object>> addBoardGameToCategory(
            @PathVariable Long boardGameId,
            @PathVariable Long categoryId) {

        BoardGame game = catalogService.addBoardGameToCategory(boardGameId, categoryId);
        BoardGameResponseDTO responseData = BoardGameResponseDTO.fromEntity(game);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.OK);
    }


    /**
     * Searches board games by category name.
     *
     * @param category category name
     * @return HTTP 200 with the matching board games
     */
    @GetMapping("/board-games/search")
    public ResponseEntity<Map<String, Object>> searchByCategory(@RequestParam String category) {
        List<BoardGameDocument> results = catalogService.searchByCategory(category);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(results);

        return ResponseEntity.ok(wrapper.getResponse());
    }


    /**
     * Returns all board games in the catalog.
     *
     * @return HTTP 200 with the board game summaries
     */
    @GetMapping
    public ResponseEntity<List<BoardGameSummaryDTO>> getAllBoardGames() {
        return ResponseEntity.ok(catalogService.getAllBoardGames());
    }

    /**
     * Returns all reviews stored in the catalog.
     *
     * @return HTTP 200 with the review list
     */
    @GetMapping("/reviews")
    public ResponseEntity<List<ReviewDTO>> getAllReviews() {
        return ResponseEntity.ok(catalogService.getAllReviews());
    }


}
