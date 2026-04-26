package fel.cvut.nss.catalog_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fel.cvut.nss.catalog_service.Model.Category;
import fel.cvut.nss.catalog_service.controller.error.GlobalExceptionHandler;
import fel.cvut.nss.catalog_service.dto.BoardGameSummaryDTO;
import fel.cvut.nss.catalog_service.exception.CategoryAlreadyExistsException;
import fel.cvut.nss.catalog_service.service.CatalogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CatalogController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class CatalogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CatalogService catalogService;

    @Test
    void addNewCategory_returnsCreatedResponse() throws Exception {
        Category category = new Category("Strategie");
        category.setId(1L);

        when(catalogService.addCategory(anyString())).thenReturn(category);

        mockMvc.perform(post("/api/catalog/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryPayload("Strategie"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Strategie"));
    }

    @Test
    void addNewCategory_whenCategoryExists_returnsConflict() throws Exception {
        when(catalogService.addCategory(anyString()))
                .thenThrow(new CategoryAlreadyExistsException("Category already exists"));

        mockMvc.perform(post("/api/catalog/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryPayload("Strategie"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CATEGORY_ALREADY_EXISTS"))
                .andExpect(jsonPath("$.message").value("Category already exists"));
    }
    @Test
    void addBoardGame_withInvalidPayload_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/catalog/board-games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
    @Test
    void addBoardGame_withoutContentType_returnsUnsupportedMediaType() throws Exception {
        mockMvc.perform(post("/api/catalog/board-games")
                        .content("{}"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void getAllBoardGames_returnsList() throws Exception {
        when(catalogService.getAllBoardGames()).thenReturn(List.of(
                new BoardGameSummaryDTO(1L, "Catan", "Kosmos", new BigDecimal("35.00"), List.of("Strategie"))
        ));

        mockMvc.perform(get("/api/catalog"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Catan"));
    }

    @Test
    void getAllBoardGames_whenEmpty_returnsEmptyList() throws Exception {
        when(catalogService.getAllBoardGames()).thenReturn(List.of());

        mockMvc.perform(get("/api/catalog"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    private record CategoryPayload(String name) {}
}