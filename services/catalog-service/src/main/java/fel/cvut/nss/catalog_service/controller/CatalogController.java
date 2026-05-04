package fel.cvut.nss.catalog_service.controller;

import fel.cvut.nss.catalog_service.Model.BoardGame;
import fel.cvut.nss.catalog_service.Model.Category;
import fel.cvut.nss.catalog_service.Model.Review;
import fel.cvut.nss.catalog_service.dto.*;
import fel.cvut.nss.catalog_service.response.ResponseWrapper;
import fel.cvut.nss.catalog_service.search.BoardGameDocument;
import fel.cvut.nss.catalog_service.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalog")
/**
 * @author Matěj Kovařík
 */
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @PostMapping("/categories")
    public ResponseEntity<Map<String, Object>> addNewCategory(@Valid @RequestBody CategoryDTO dto) {
        Category createdCategory = catalogService.addCategory(dto.name());

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(createdCategory);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    @PostMapping("/board-games")
    public ResponseEntity<Map<String, Object>> addBoardGame(@Valid @RequestBody BoardGameRequestDTO dto) {
        BoardGame savedGame = catalogService.addBoardGame(dto);
        BoardGameResponseDTO responseData = BoardGameResponseDTO.fromEntity(savedGame);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Map<String, Object>> removeReview(@PathVariable Long reviewId) {
        catalogService.removeReview(reviewId);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return ResponseEntity.ok(wrapper.getResponse());
    }

    @GetMapping("/board-games/{gameId}")
    public ResponseEntity<Map<String, Object>> getBoardGameDetail(@PathVariable Long gameId) {
        BoardGameDetailDTO detail = catalogService.getBoardGameDetail(gameId);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(detail);

        return ResponseEntity.ok(wrapper.getResponse());
    }

    @PostMapping("/reviews")
    public ResponseEntity<Map<String, Object>> addReview(@Valid @RequestBody ReviewRequestDTO dto) {
        Review review = catalogService.addReview(dto);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(review);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    @PutMapping("/board-games/{boardGameId}/categories/{categoryId}")
    public ResponseEntity<Map<String, Object>> addBoardGameToCategory(
            @PathVariable Long boardGameId,
            @PathVariable Long categoryId) {

        BoardGame game = catalogService.addBoardGameToCategory(boardGameId, categoryId);
        BoardGameResponseDTO responseData = BoardGameResponseDTO.fromEntity(game);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.OK);
    }

    @GetMapping("/board-games/search")
    public ResponseEntity<Map<String, Object>> searchByCategory(@RequestParam String category) {
        List<BoardGameDocument> results = catalogService.searchByCategory(category);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(results);

        return ResponseEntity.ok(wrapper.getResponse());
    }

    @GetMapping
    public ResponseEntity<List<BoardGameSummaryDTO>> getAllBoardGames() {
        return ResponseEntity.ok(catalogService.getAllBoardGames());
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<ReviewDTO>> getAllReviews() {
        return ResponseEntity.ok(catalogService.getAllReviews());
    }


}
