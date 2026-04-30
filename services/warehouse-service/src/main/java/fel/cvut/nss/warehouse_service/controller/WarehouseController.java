package fel.cvut.nss.warehouse_service.controller;

import fel.cvut.nss.warehouse_service.dto.*;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.response.ResponseWrapper;
import fel.cvut.nss.warehouse_service.service.WarehouseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/warehouse")
public class WarehouseController {

    private final WarehouseService warehouseService;

    @Autowired
    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getWarehouse(@PathVariable Long id) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(new WarehouseResponseDTO(warehouseService.getWarehouse(id)));
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<Map<String, Object>> createWarehouse(@RequestBody String name) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(new WarehouseResponseDTO(warehouseService.createWarehouse(name)));
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    @PutMapping("/")
    public ResponseEntity<Map<String, Object>> editWarehouse (@Valid @RequestBody WarehouseRequestDTO warehouseRequestDTO) {
        warehouseService.updateWarehouse(
                warehouseRequestDTO.toEntity(
                        warehouseService.getFilteredBoardGameItems(warehouseRequestDTO.id())
                )
        );
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/items/")
    public ResponseEntity<Map<String, Object>> addItem(@Valid @RequestBody BoardGameItemRequestDTO boardGameItemRequestDTO) {
        ResponseWrapper wrapper = new ResponseWrapper();
        BoardGameItem bgi = boardGameItemRequestDTO.toEntity(warehouseService.getWarehouse(boardGameItemRequestDTO.id()));
        wrapper.setData(new BoardGameItemResponseDTO(warehouseService.addItem(bgi, true)));
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<Map<String, Object>> getItem(@PathVariable Long id) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(warehouseService.getItem(id));
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.OK);
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Map<String, Object>> deleteItem(@PathVariable Long id) {
        warehouseService.deleteItem(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
