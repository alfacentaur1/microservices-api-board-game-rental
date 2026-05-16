package fel.cvut.nss.catalog_service.service;

import fel.cvut.nss.catalog_service.client.UserServiceClient;
import fel.cvut.nss.catalog_service.client.WarehouseServiceClient;
import fel.cvut.nss.catalog_service.dto.BoardGameDetailDTO;
import fel.cvut.nss.catalog_service.dto.BoardGameItemDTO;
import fel.cvut.nss.catalog_service.dto.BoardGameRequestDTO;
import fel.cvut.nss.catalog_service.dto.ReviewRequestDTO;
import fel.cvut.nss.catalog_service.exception.BoardGameNotFoundException;
import fel.cvut.nss.catalog_service.exception.CategoryAlreadyExistsException;
import fel.cvut.nss.catalog_service.exception.CategoryNotFoundException;
import fel.cvut.nss.catalog_service.model.BoardGame;
import fel.cvut.nss.catalog_service.model.Category;
import fel.cvut.nss.catalog_service.model.Review;
import fel.cvut.nss.catalog_service.repository.BoardGameRepository;
import fel.cvut.nss.catalog_service.repository.CategoryRepository;
import fel.cvut.nss.catalog_service.repository.ReviewRepository;
import fel.cvut.nss.catalog_service.search.BoardGameSearchInterface;
import fel.cvut.nss.catalog_service.search.BoardGameSearchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private BoardGameRepository boardGameRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserServiceClient userServiceClient;

    @Mock
    private WarehouseServiceClient warehouseServiceClient;

    @Mock
    private BoardGameSearchRepository boardGameSearchRepository;

    @Mock
    private BoardGameSearchInterface boardGameSearchService;

    private CatalogService catalogService;

    @BeforeEach
    void setUp() {
        catalogService = new CatalogService(
                categoryRepository,
                boardGameRepository,
                reviewRepository,
                userServiceClient,
                warehouseServiceClient,
                boardGameSearchRepository,
                boardGameSearchService
        );
    }

    @Test
    void addBoardGame_whenCategoryMissing_throwsCategoryNotFoundException() {
        // Arrange
        BoardGameRequestDTO dto = new BoardGameRequestDTO(
                "Game Name",
                "Description",
                "Manufacturer",
                java.math.BigDecimal.valueOf(29.99),
                List.of(999L)  // Non-existent category ID
        );

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(CategoryNotFoundException.class, () -> catalogService.addBoardGame(dto));
        verify(boardGameRepository, never()).save(any());
    }

    @Test
    void addBoardGame_withValidInput_savesGameAndSyncsSearchDocument() {
        // Arrange
        BoardGameRequestDTO dto = new BoardGameRequestDTO(
                "Catan",
                "Strategy board game",
                "Catan GmbH",
                java.math.BigDecimal.valueOf(39.99),
                List.of(1L)
        );

        Category category = new Category();
        category.setId(1L);
        category.setName("Strategy");

        BoardGame boardGame = new BoardGame();
        boardGame.setId(1L);
        boardGame.setName(dto.name());
        boardGame.setDescription(dto.description());
        boardGame.setManufacturer(dto.manufacturer());
        boardGame.setPrice(dto.price());
        boardGame.setCategories(java.util.Set.of(category));

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(boardGameRepository.save(any())).thenReturn(boardGame);

        // Act
        BoardGame result = catalogService.addBoardGame(dto);

        // Assert
        assertNotNull(result);
        assertEquals(dto.name(), result.getName());
        verify(boardGameRepository).save(any());
        verify(boardGameSearchService).save(any());
    }

    @Test
    void addCategory_whenNameExists_throwsCategoryAlreadyExistsException() {
        // Arrange
        String categoryName = "Strategy";
        when(categoryRepository.existsByName(categoryName)).thenReturn(true);

        // Act & Assert
        assertThrows(CategoryAlreadyExistsException.class, () -> catalogService.addCategory(categoryName));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void getBoardGameDetail_existingGame_returnsMappedDetail() {
        // Arrange
        Long gameId = 1L;
        BoardGame boardGame = new BoardGame();
        boardGame.setId(gameId);
        boardGame.setName("Catan");
        boardGame.setDescription("Strategy game");
        boardGame.setManufacturer("Catan GmbH");
        boardGame.setPrice(java.math.BigDecimal.valueOf(39.99));

        BoardGameItemDTO warehouseItem = new BoardGameItemDTO(1L, 1, "Available");

        when(boardGameRepository.findById(gameId)).thenReturn(Optional.of(boardGame));
        when(warehouseServiceClient.getItemsForGame(gameId)).thenReturn(List.of(warehouseItem));

        // Act
        BoardGameDetailDTO result = catalogService.getBoardGameDetail(gameId);

        // Assert
        assertNotNull(result);
        assertEquals(gameId, result.id());
        assertEquals("Catan", result.name());
    }

    @Test
    void removeReview_existingReview_deletesAndDecreasesKarma() {
        // Arrange
        Long reviewId = 1L;
        Long userId = 100L;

        Review review = new Review();
        review.setId(reviewId);
        review.setUserId(userId);
        review.setComment("Great game!");
        review.setValue(5);

        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));

        // Act
        catalogService.removeReview(reviewId);

        // Assert
        verify(reviewRepository).delete(review);
        verify(userServiceClient).decreaseKarma(userId);
    }
}

