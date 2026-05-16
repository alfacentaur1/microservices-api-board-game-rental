package fel.cvut.nss.catalog_service.service;

import fel.cvut.nss.catalog_service.model.BoardGame;
import fel.cvut.nss.catalog_service.model.Category;
import fel.cvut.nss.catalog_service.model.Review;
import fel.cvut.nss.catalog_service.client.UserServiceClient;
import fel.cvut.nss.catalog_service.dto.*;
import fel.cvut.nss.catalog_service.client.WarehouseServiceClient;
import fel.cvut.nss.catalog_service.exception.BoardGameNotFoundException;
import fel.cvut.nss.catalog_service.exception.CategoryAlreadyExistsException;
import fel.cvut.nss.catalog_service.exception.CategoryNotFoundException;
import fel.cvut.nss.catalog_service.exception.ReviewNotFoundException;
import fel.cvut.nss.catalog_service.repository.BoardGameRepository;
import fel.cvut.nss.catalog_service.repository.CategoryRepository;
import fel.cvut.nss.catalog_service.repository.ReviewRepository;
import fel.cvut.nss.catalog_service.search.BoardGameDocument;
import fel.cvut.nss.catalog_service.search.BoardGameSearchRepository;
import fel.cvut.nss.catalog_service.search.BoardGameSearchInterface;
import jakarta.transaction.Transactional;
import lombok.extern.java.Log;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Log
@Service
/**
 * @author Matěj Kovařík
 */
public class CatalogService implements CatalogServiceInterface {
    private final CategoryRepository categoryRepository;
    private final BoardGameRepository boardGameRepository;
    private final ReviewRepository reviewRepository;
    private final UserServiceClient userServiceClient;
    private final WarehouseServiceClient warehouseServiceClient;
    private final BoardGameSearchRepository boardGameSearchRepository;
    private final BoardGameSearchInterface boardGameSearchService;

    /**
     * Creates a new catalog service.
     *
     * @param categoryRepository repository for categories
     * @param boardGameRepository repository for board games
     * @param reviewRepository repository for reviews
     * @param userServiceClient client used to update user karma
     * @param warehouseServiceClient client used to fetch warehouse stock data
     * @param boardGameSearchService search service for board game indexing and retrieval
     */
    public CatalogService(CategoryRepository categoryRepository,
                          BoardGameRepository boardGameRepository,
                          ReviewRepository reviewRepository,
                          UserServiceClient userServiceClient,
                          WarehouseServiceClient warehouseServiceClient,
                          BoardGameSearchRepository boardGameSearchRepository,
                          BoardGameSearchInterface boardGameSearchService) {
        this.categoryRepository = categoryRepository;
        this.boardGameRepository = boardGameRepository;
        this.reviewRepository = reviewRepository;
        this.userServiceClient = userServiceClient;
        this.warehouseServiceClient = warehouseServiceClient;
        this.boardGameSearchRepository = boardGameSearchRepository;
        this.boardGameSearchService = boardGameSearchService;
    }

    /**
     * Creates a new category if it does not already exist.
     *
     * @param name category name
     * @return persisted category
     * @throws CategoryAlreadyExistsException when a category with the same name already exists
     */
    @Transactional
    public Category addCategory(String name) {
        if (Boolean.TRUE.equals(categoryRepository.existsByName(name))) {
            throw new CategoryAlreadyExistsException(name);
        }
        Category category = new Category();
        category.setName(name);
        return categoryRepository.save(category);
    }
    //all entries - when we add new game or change categories of existing game
    // we need to evict all cached board games, because they can be affected by this change
    // (new game in list, or game moved to another category)
    @CacheEvict(value = "boardGames", allEntries = true)
    @Transactional
    /**
     * Creates a new board game and synchronizes it to search storage.
     *
     * @param dto board game payload
     * @return persisted board game
     * @throws CategoryNotFoundException when one of the referenced categories does not exist
     */
    public BoardGame addBoardGame(BoardGameRequestDTO dto) {
        BoardGame game = new BoardGame();
        game.setName(dto.name());
        game.setDescription(dto.description());
        game.setManufacturer(dto.manufacturer());
        game.setPrice(dto.price());

        if (dto.categoryIds() != null && !dto.categoryIds().isEmpty()) {
            Set<Category> categories = dto.categoryIds().stream()
                    .map(id -> categoryRepository.findById(id)
                            .orElseThrow(() -> new CategoryNotFoundException("Category with id " + id + " not found")))
                    .collect(Collectors.toSet());
            game.setCategories(categories);
        }

        BoardGame savedGame = boardGameRepository.save(game);
        
        // ...existing code...
        try {
            BoardGameSearchDTO searchDto = new BoardGameSearchDTO(
                    savedGame.getId(),
                    savedGame.getName(),
                    savedGame.getManufacturer(),
                    savedGame.getPrice(),
                    savedGame.getCategories().stream().map(Category::getName).toList()
            );
            boardGameSearchService.save(searchDto);
        } catch (Exception e) {
            log.warning("Failed to sync board game to Elasticsearch, id=" + savedGame.getId() + ": " + e.getMessage());
        }

        return savedGame;
    }

    @CacheEvict(value = "reviews",allEntries = true)
    @Transactional
    /**
     * Deletes a review and decreases the author's karma.
     *
     * @param reviewId identifier of the review to remove
     * @throws ReviewNotFoundException when the review does not exist
     */
    public void removeReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));
        Long authorId = review.getUserId();

        reviewRepository.delete(review);
        userServiceClient.decreaseKarma(authorId);
    }
    @Transactional(Transactional.TxType.REQUIRED)
    /**
     * Returns a detailed view of a board game.
     *
     * @param gameId identifier of the board game
     * @return board game detail DTO enriched with warehouse items
     * @throws BoardGameNotFoundException when the game does not exist
     */
    public BoardGameDetailDTO getBoardGameDetail(Long gameId) {
        BoardGame game = boardGameRepository.findById(gameId)
                .orElseThrow(() -> new BoardGameNotFoundException(gameId));

        List<BoardGameItemDTO> warehouseItems = warehouseServiceClient.getItemsForGame(gameId);

        return BoardGameDetailDTO.fromEntity(game, warehouseItems);
    }

    @CacheEvict(value = "reviews", allEntries = true)
    @Transactional
    /**
     * Adds a review to a board game.
     *
     * @param dto review payload
     * @return persisted review
     * @throws BoardGameNotFoundException when the board game does not exist
     */
    public Review addReview(ReviewRequestDTO dto) {
        BoardGame game = boardGameRepository.findById(dto.boardGameId())
                .orElseThrow(() -> new BoardGameNotFoundException(dto.boardGameId()));

        Review review = new Review();
        review.setComment(dto.comment());
        review.setValue(dto.value());
        review.setUserId(dto.userId());
        review.setCreatedAt((int) Instant.now().getEpochSecond());

        game.addReview(review);
        return reviewRepository.save(review);
    }
    @CacheEvict(value = "boardGames", allEntries = true)
    @Transactional
    /**
     * Assigns a category to an existing board game and syncs to search storage.
     *
     * @param boardGameId identifier of the board game
     * @param categoryId identifier of the category
     * @return updated board game
     * @throws BoardGameNotFoundException when the board game does not exist
     * @throws CategoryNotFoundException when the category does not exist
     */
    public BoardGame addBoardGameToCategory(Long boardGameId, Long categoryId) {
        BoardGame game = boardGameRepository.findById(boardGameId)
                .orElseThrow(() -> new BoardGameNotFoundException(boardGameId));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("Category with id " + categoryId + " not found"));

        game.getCategories().add(category);
        BoardGame savedGame = boardGameRepository.save(game);

        // ...existing code...
        try {
            BoardGameSearchDTO searchDto = new BoardGameSearchDTO(
                    savedGame.getId(),
                    savedGame.getName(),
                    savedGame.getManufacturer(),
                    savedGame.getPrice(),
                    savedGame.getCategories().stream().map(Category::getName).toList()
            );
            boardGameSearchService.save(searchDto);
        } catch (Exception e) {
            log.warning("Failed to sync board game to Elasticsearch, id=" + boardGameId + ": " + e.getMessage());
        }

        return savedGame;
    }

    /**
     * Searches board games by category name.
     *
     * @param category category name
     * @return matching board game documents
     * @throws CategoryNotFoundException when the category does not exist in search storage
     */
    @Override
    public java.util.List<fel.cvut.nss.catalog_service.search.BoardGameDocument> searchByCategory(String category) {
        java.util.List<fel.cvut.nss.catalog_service.search.BoardGameDocument> results = boardGameSearchRepository.findByCategories(category);
        if (results.isEmpty()) {
            throw new CategoryNotFoundException("Category with name " + category + " not found");
        }
        return results;
    }

    /**
     * Returns all board games as summary DTOs.
     *
     * @return list of board game summaries
     */
    @Cacheable("boardGames")
    public List<BoardGameSummaryDTO> getAllBoardGames() {
        return boardGameRepository.findAll()
                .stream()
                .map(BoardGameSummaryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Returns all reviews as DTOs.
     *
     * @return list of reviews
     */
    @Cacheable("reviews")
    public List<ReviewDTO> getAllReviews() {
        return reviewRepository.findAll()
                .stream()
                .map(ReviewDTO::fromEntity)
                .collect(Collectors.toList());
    }

}
