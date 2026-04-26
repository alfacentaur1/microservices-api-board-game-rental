package fel.cvut.nss.catalog_service.service;

import fel.cvut.nss.catalog_service.Model.BoardGame;
import fel.cvut.nss.catalog_service.Model.Category;
import fel.cvut.nss.catalog_service.Model.Review;
import fel.cvut.nss.catalog_service.client.UserServiceClient;
import fel.cvut.nss.catalog_service.client.WarehouseServiceClient;
import fel.cvut.nss.catalog_service.dto.BoardGameDetailDTO;
import fel.cvut.nss.catalog_service.dto.BoardGameItemDTO;
import fel.cvut.nss.catalog_service.dto.BoardGameRequestDTO;
import fel.cvut.nss.catalog_service.exception.CategoryAlreadyExistsException;
import fel.cvut.nss.catalog_service.exception.CategoryNotFoundException;
import fel.cvut.nss.catalog_service.repository.BoardGameRepository;
import fel.cvut.nss.catalog_service.repository.CategoryRepository;
import fel.cvut.nss.catalog_service.repository.ReviewRepository;
import fel.cvut.nss.catalog_service.search.BoardGameDocument;
import fel.cvut.nss.catalog_service.search.BoardGameSearchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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

    private CatalogService catalogService;

    @BeforeEach
    void setUp() {
        catalogService = new CatalogService(
                categoryRepository,
                boardGameRepository,
                reviewRepository,
                userServiceClient,
                warehouseServiceClient,
                boardGameSearchRepository
        );
    }

    @Test
    void addCategory_whenNameExists_throwsCategoryAlreadyExistsException() {
        when(categoryRepository.existsByName("Strategie")).thenReturn(true);

        assertThrows(CategoryAlreadyExistsException.class, () -> catalogService.addCategory("Strategie"));
    }

    @Test
    void addBoardGame_whenCategoryMissing_throwsCategoryNotFoundException() {
        BoardGameRequestDTO dto = new BoardGameRequestDTO(
                "Terraforming Mars",
                "Engine builder",
                "FryxGames",
                new BigDecimal("49.90"),
                List.of(999L)
        );
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> catalogService.addBoardGame(dto));
    }

    @Test
    void addBoardGame_withValidInput_savesGameAndSyncsSearchDocument() {
        Category strategy = new Category("Strategie");
        strategy.setId(1L);

        BoardGameRequestDTO dto = new BoardGameRequestDTO(
                "Catan",
                "Trading and building",
                "Kosmos",
                new BigDecimal("35.00"),
                List.of(1L)
        );

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(strategy));
        when(boardGameRepository.save(any(BoardGame.class))).thenAnswer(invocation -> {
            BoardGame game = invocation.getArgument(0);
            game.setId(10L);
            return game;
        });

        BoardGame savedGame = catalogService.addBoardGame(dto);

        assertEquals(10L, savedGame.getId());
        assertEquals("Catan", savedGame.getName());
        assertEquals(1, savedGame.getCategories().size());

        ArgumentCaptor<BoardGameDocument> documentCaptor = ArgumentCaptor.forClass(BoardGameDocument.class);
        verify(boardGameSearchRepository).save(documentCaptor.capture());

        BoardGameDocument document = documentCaptor.getValue();
        assertEquals(10L, document.getId());
        assertEquals("Catan", document.getName());
        assertTrue(document.getCategories().contains("Strategie"));
    }

    @Test
    void removeReview_existingReview_deletesAndDecreasesKarma() {
        Review review = new Review();
        review.setId(5L);
        review.setUserId(42L);

        when(reviewRepository.findById(5L)).thenReturn(Optional.of(review));

        catalogService.removeReview(5L);

        verify(reviewRepository).delete(review);
        verify(userServiceClient).decreaseKarma(42L);
    }

    @Test
    void getBoardGameDetail_existingGame_returnsMappedDetail() {
        BoardGame game = new BoardGame();
        game.setId(7L);
        game.setName("Azul");
        game.setDescription("Tile drafting");
        game.setManufacturer("Plan B Games");
        game.setPrice(new BigDecimal("29.90"));

        Category abstractCategory = new Category("Abstract");
        game.setCategories(Set.of(abstractCategory));

        List<BoardGameItemDTO> warehouseItems = List.of(new BoardGameItemDTO(1L, 12345, "AVAILABLE"));

        when(boardGameRepository.findById(7L)).thenReturn(Optional.of(game));
        when(warehouseServiceClient.getItemsForGame(7L)).thenReturn(warehouseItems);

        BoardGameDetailDTO detail = catalogService.getBoardGameDetail(7L);

        assertEquals(7L, detail.id());
        assertEquals("Azul", detail.name());
        assertEquals(1, detail.categories().size());
        assertEquals(1, detail.warehouseItems().size());
    }
}

