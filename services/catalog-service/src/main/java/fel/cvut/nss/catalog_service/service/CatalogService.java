package fel.cvut.nss.catalog_service.service;

import fel.cvut.nss.catalog_service.Model.BoardGame;
import fel.cvut.nss.catalog_service.Model.Category;
import fel.cvut.nss.catalog_service.Model.Review;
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
import jakarta.transaction.Transactional;
import lombok.extern.java.Log;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Log
@Service
public class CatalogService {
    private final CategoryRepository categoryRepository;
    private final BoardGameRepository boardGameRepository;
    private final ReviewRepository reviewRepository;
    private final UserServiceClient userServiceClient;
    private final WarehouseServiceClient warehouseServiceClient;

    public CatalogService(CategoryRepository categoryRepository, BoardGameRepository boardGameRepository, ReviewRepository reviewRepository, UserServiceClient userServiceClient, WarehouseServiceClient warehouseServiceClient) {
        this.categoryRepository = categoryRepository;
        this.boardGameRepository = boardGameRepository;
        this.reviewRepository = reviewRepository;
        this.userServiceClient = userServiceClient;
        this.warehouseServiceClient = warehouseServiceClient;
    }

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
        return boardGameRepository.save(game);
    }

    @CacheEvict(value = "reviews",allEntries = true)
    @Transactional
    public void removeReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));
        Long authorId = review.getUserId();

        reviewRepository.delete(review);
        //remote call to user service to decrease karma of the review author
        userServiceClient.decreaseKarma(authorId);
    }

    public BoardGameDetailDTO getBoardGameDetail(Long gameId) {
        BoardGame game = boardGameRepository.findById(gameId)
                .orElseThrow(() -> new BoardGameNotFoundException(gameId));

        List<BoardGameItemDTO> warehouseItems = warehouseServiceClient.getItemsForGame(gameId);

        return BoardGameDetailDTO.fromEntity(game, warehouseItems);
    }

    @CacheEvict(value = "reviews", allEntries = true)
    @Transactional
    public Review addReview(ReviewRequestDTO dto) {
        BoardGame game = boardGameRepository.findById(dto.boardGameId())
                .orElseThrow(() -> new BoardGameNotFoundException(dto.boardGameId()));

        Review review = new Review();
        review.setComment(dto.comment());
        review.setValue(dto.value());
        review.setUserId(dto.userId());
        review.setCreatedAt((int) (System.currentTimeMillis() / 1000));

        game.addReview(review);

        return reviewRepository.save(review);
    }
    @CacheEvict(value = "boardGames", allEntries = true)
    @Transactional
    public BoardGame addBoardGameToCategory(Long boardGameId, Long categoryId) {
        BoardGame game = boardGameRepository.findById(boardGameId)
                .orElseThrow(() -> new BoardGameNotFoundException(boardGameId));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("Category with id " + categoryId + " not found"));

        game.getCategories().add(category);

        return boardGameRepository.save(game);
    }

    @Cacheable("boardGames")
    public List<BoardGameSummaryDTO> getAllBoardGames() {
        return boardGameRepository.findAll()
                .stream()
                .map(BoardGameSummaryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Cacheable("reviews")
    public List<ReviewDTO> getAllReviews() {
        return reviewRepository.findAll()
                .stream()
                .map(ReviewDTO::fromEntity)
                .collect(Collectors.toList());
    }


}
