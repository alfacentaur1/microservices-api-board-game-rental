package fel.cvut.nss.warehouse_service.controller;

import fel.cvut.nss.warehouse_service.dto.BoardGameItemRequestDTO;
import fel.cvut.nss.warehouse_service.dto.BoardGameItemResponseDTO;
import fel.cvut.nss.warehouse_service.dto.WarehouseRequestDTO;
import fel.cvut.nss.warehouse_service.dto.WarehouseResponseDTO;
import fel.cvut.nss.warehouse_service.exception.ItemAlreadyExists;
import fel.cvut.nss.warehouse_service.exception.ObjectNotFoundException;
import fel.cvut.nss.warehouse_service.exception.WarehouseAlreadyExists;
import fel.cvut.nss.warehouse_service.response.ResponseWrapper;
import fel.cvut.nss.warehouse_service.service.WarehouseService;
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
}
