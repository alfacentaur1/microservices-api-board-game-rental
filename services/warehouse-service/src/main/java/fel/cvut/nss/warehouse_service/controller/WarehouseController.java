package fel.cvut.nss.warehouse_service.controller;

import fel.cvut.nss.warehouse_service.dto.BoardGameItemRequestDTO;
import fel.cvut.nss.warehouse_service.dto.BoardGameItemResponseDTO;
import fel.cvut.nss.warehouse_service.dto.WarehouseRequestDTO;
import fel.cvut.nss.warehouse_service.dto.WarehouseResponseDTO;
import fel.cvut.nss.warehouse_service.exception.ItemAlreadyExists;
import fel.cvut.nss.warehouse_service.exception.ObjectNotFoundException;
import fel.cvut.nss.warehouse_service.exception.WarehouseAlreadyExists;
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
    public ResponseEntity<Map<String, Object>> getWarehouse(Long id) {
        ResponseWrapper wrapper = new ResponseWrapper();
        try {
            wrapper.setData(new WarehouseResponseDTO(warehouseService.getWarehouse(id)));
            return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.OK);
        } catch (ObjectNotFoundException exception) {
            return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/")
    public ResponseEntity<Map<String, Object>> createWarehouse(@RequestBody String name) {
        ResponseWrapper wrapper = new ResponseWrapper();
        try {
            wrapper.setData(new WarehouseResponseDTO(warehouseService.createWarehouse(name)));
            return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
        } catch (WarehouseAlreadyExists exception) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
    }

    @PutMapping("/")
    public ResponseEntity<Map<String, Object>> editWarehouse (@Valid @RequestBody WarehouseRequestDTO warehouseRequestDTO) {
        try {
            boolean result = warehouseService.updateWarehouse(
                    warehouseRequestDTO.toEntity(
                            warehouseService.getFilteredBoardGameItems(warehouseRequestDTO.id())
                    )
            );
            return new ResponseEntity<>(result ? HttpStatus.OK : HttpStatus.FORBIDDEN);
        }
        catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/items/")
    public ResponseEntity<Map<String, Object>> addItem(@Valid @RequestBody BoardGameItemRequestDTO boardGameItemRequestDTO) {
        ResponseWrapper wrapper = new ResponseWrapper();
        BoardGameItem bgi = boardGameItemRequestDTO.toEntity(warehouseService.getWarehouse(boardGameItemRequestDTO.id()));
        try {
            wrapper.setData(new BoardGameItemResponseDTO(warehouseService.addItem(
                    bgi
            )));
            return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
        }
        catch (ItemAlreadyExists exception) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
        catch (ObjectNotFoundException exception) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<Map<String, Object>> getItem(@PathVariable Long id) {
        ResponseWrapper wrapper = new ResponseWrapper();
        try {
            wrapper.setData(warehouseService.getItem(id));
            return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.OK);
        }
        catch (ObjectNotFoundException exception) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Map<String, Object>> deleteItem(@PathVariable Long id) {
        try {
            warehouseService.deleteItem(id);
            return new ResponseEntity<>(HttpStatus.ACCEPTED);
        }
        catch (ObjectNotFoundException exception) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
