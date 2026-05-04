package fel.cvut.nss.warehouse_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fel.cvut.nss.warehouse_service.dto.AddressDTO;
import fel.cvut.nss.warehouse_service.dto.BoardGameItemRequestDTO;
import fel.cvut.nss.warehouse_service.dto.WarehouseRequestDTO;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.model.Warehouse;
import fel.cvut.nss.warehouse_service.service.WarehouseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static fel.cvut.nss.warehouse_service.model.BOARD_GAME_STATE.NEW;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests warehouse controller endpoints.
 *
 * @author Matěj Kovařík
 */
@ExtendWith(MockitoExtension.class)
public class WarehouseControllerTest {
    private static final Long WAREHOUSE_ID = 1L;
    private static final String WAREHOUSE_NAME = "Central warehouse";

    @Mock
    private WarehouseService warehouseService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new WarehouseController(warehouseService)).build();
        objectMapper = new ObjectMapper();
    }

    /**
     * Verifies that the warehouse detail endpoint returns a wrapped warehouse response.
     */
    @Test
    void getWarehouseReturnsWrappedWarehouse() throws Exception {
        when(warehouseService.getWarehouse(WAREHOUSE_ID)).thenReturn(mockWarehouse(WAREHOUSE_ID, WAREHOUSE_NAME));

        mockMvc.perform(get("/api/warehouse/{id}", WAREHOUSE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(WAREHOUSE_ID))
                .andExpect(jsonPath("$.data.name").value(WAREHOUSE_NAME))
                .andExpect(jsonPath("$.data.boardGameItemsInfo", hasSize(0)));

        verify(warehouseService).getWarehouse(WAREHOUSE_ID);
    }

    /**
     * Verifies that the warehouse creation endpoint returns the created warehouse response.
     */
    @Test
    void createWarehouseReturnsCreatedWarehouse() throws Exception {
        when(warehouseService.createWarehouse(WAREHOUSE_NAME)).thenReturn(mockWarehouse(WAREHOUSE_ID, WAREHOUSE_NAME));

        mockMvc.perform(post("/api/warehouse/")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(WAREHOUSE_NAME))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(WAREHOUSE_ID))
                .andExpect(jsonPath("$.data.name").value(WAREHOUSE_NAME));

        verify(warehouseService).createWarehouse(WAREHOUSE_NAME);
    }

    /**
     * Verifies that the warehouse update endpoint delegates update data to the service.
     */
    @Test
    void editWarehouseUpdatesWarehouse() throws Exception {
        WarehouseRequestDTO request = new WarehouseRequestDTO(
                WAREHOUSE_ID,
                WAREHOUSE_NAME,
                new AddressDTO("Prague", "Czech Republic", 16000, "Main", "1"),
                List.of()
        );

        when(warehouseService.getFilteredBoardGameItems(WAREHOUSE_ID)).thenReturn(List.of());

        mockMvc.perform(put("/api/warehouse/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(warehouseService).getFilteredBoardGameItems(WAREHOUSE_ID);
        verify(warehouseService).updateWarehouse(any(Warehouse.class));
    }

    /**
     * Verifies that the item creation endpoint returns a wrapped created item response.
     */
    @Test
    void addItemReturnsCreatedItem() throws Exception {
        BoardGameItemRequestDTO request = new BoardGameItemRequestDTO(
                WAREHOUSE_ID,
                NEW,
                1001,
                WAREHOUSE_ID,
                10L,
                20L
        );
        Warehouse warehouse = mockWarehouse(WAREHOUSE_ID, WAREHOUSE_NAME);
        BoardGameItem item = new BoardGameItem(null, NEW, 1001, warehouse, 10L, 20L);

        when(warehouseService.getWarehouse(WAREHOUSE_ID)).thenReturn(warehouse);
        when(warehouseService.addItem(any(BoardGameItem.class), eq(true))).thenReturn(item);

        mockMvc.perform(post("/api/warehouse/items/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.boardGameState").value(NEW.name()))
                .andExpect(jsonPath("$.data.serialNumber").value(1001))
                .andExpect(jsonPath("$.data.warehouseId").value(WAREHOUSE_ID))
                .andExpect(jsonPath("$.data.catalogGameId").value(10L))
                .andExpect(jsonPath("$.data.loanGameId").value(20L));

        verify(warehouseService).getWarehouse(WAREHOUSE_ID);
        verify(warehouseService).addItem(any(BoardGameItem.class), eq(true));
    }

    /**
     * Verifies that the item detail endpoint returns a wrapped item response.
     */
    @Test
    void getItemReturnsWrappedItem() throws Exception {
        BoardGameItem item = new BoardGameItem(null, NEW, 1001, mockWarehouse(WAREHOUSE_ID, WAREHOUSE_NAME), 10L, 20L);

        when(warehouseService.getItem(10L)).thenReturn(item);

        mockMvc.perform(get("/api/warehouse/items/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.boardGameState").value(NEW.name()))
                .andExpect(jsonPath("$.data.serialNumber").value(1001));

        verify(warehouseService).getItem(10L);
    }

    /**
     * Verifies that the item deletion endpoint delegates deletion to the service.
     */
    @Test
    void deleteItemDeletesItem() throws Exception {
        mockMvc.perform(delete("/api/warehouse/items/{id}", 10L))
                .andExpect(status().isOk());

        verify(warehouseService).deleteItem(10L);
    }

    private Warehouse mockWarehouse(Long id, String name) {
        Warehouse warehouse = new Warehouse(name);
        warehouse.setId(id);
        warehouse.setName(name);
        warehouse.setBoardGameItems(List.of());
        return warehouse;
    }
}
