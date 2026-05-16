package fel.cvut.nss.warehouse_service.controller;

import fel.cvut.nss.warehouse_service.dto.*;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.response.ResponseWrapper;
import fel.cvut.nss.warehouse_service.service.WarehouseServiceInterface;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller exposing warehouse and board game item endpoints.
 *
 * @author Matěj Kovařík
 */
@RestController
@RequestMapping("/api/warehouse")
public class WarehouseController {

    private final WarehouseServiceInterface warehouseService;

    /**
     * Creates a controller with the warehouse service dependency.
     *
     * @param warehouseService service handling warehouse operations
     */
    @Autowired
    public WarehouseController(WarehouseServiceInterface warehouseService) {
        this.warehouseService = warehouseService;
    }

    /**
     * Returns warehouse detail by identifier.
     *
     * @param id warehouse identifier
     * @return wrapped warehouse response
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getWarehouse(@PathVariable Long id) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(new WarehouseResponseDTO(warehouseService.getWarehouse(id)));
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.OK);
    }

    /**
     * Creates a warehouse with the supplied name.
     *
     * @param name requested warehouse name
     * @return wrapped created warehouse response
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/")
    public ResponseEntity<Map<String, Object>> createWarehouse(@RequestBody String name) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(new WarehouseResponseDTO(warehouseService.createWarehouse(name)));
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    /**
     * Updates warehouse data from the request body.
     *
     * @param warehouseRequestDTO warehouse update data
     * @return empty successful response
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/")
    public ResponseEntity<Map<String, Object>> editWarehouse (@Valid @RequestBody WarehouseRequestDTO warehouseRequestDTO) {
        warehouseService.updateWarehouse(
                warehouseRequestDTO.toEntity(
                        warehouseService.getFilteredBoardGameItems(warehouseRequestDTO.id())
                )
        );
        return new ResponseEntity<>(HttpStatus.OK);
    }

    /**
     * Adds a board game item to a warehouse.
     *
     * @param boardGameItemRequestDTO item creation data
     * @return wrapped created item response
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/items/")
    public ResponseEntity<Map<String, Object>> addItem(@Valid @RequestBody BoardGameItemRequestDTO boardGameItemRequestDTO) {
        ResponseWrapper wrapper = new ResponseWrapper();
        BoardGameItem bgi = boardGameItemRequestDTO.toEntity(warehouseService.getWarehouse(boardGameItemRequestDTO.id()));
        wrapper.setData(new BoardGameItemResponseDTO(warehouseService.addItem(bgi, true)));
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    /**
     * Returns a board game item by identifier.
     *
     * @param id board game item identifier
     * @return wrapped board game item response
     */
    @GetMapping("/items/{id}")
    public ResponseEntity<Map<String, Object>> getItem(@PathVariable Long id) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(warehouseService.getItem(id));
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.OK);
    }

    /**
     * Deletes a board game item by identifier.
     *
     * @param id board game item identifier
     * @return empty successful response
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/items/{id}")
    public ResponseEntity<Map<String, Object>> deleteItem(@PathVariable Long id) {
        warehouseService.deleteItem(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
