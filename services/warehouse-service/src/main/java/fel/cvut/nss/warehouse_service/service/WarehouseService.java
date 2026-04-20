package fel.cvut.nss.warehouse_service.service;

import fel.cvut.nss.warehouse_service.exception.ItemAlreadyExists;
import fel.cvut.nss.warehouse_service.exception.ObjectNotFoundException;
import fel.cvut.nss.warehouse_service.exception.WarehouseAlreadyExists;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.model.Warehouse;
import fel.cvut.nss.warehouse_service.repository.BoardGameItemRepository;
import fel.cvut.nss.warehouse_service.repository.WarehouseRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WarehouseService {
    private final WarehouseRepository warehouseRepository;
    private final BoardGameItemRepository boardGameItemRepository;

    @Autowired
    public WarehouseService(WarehouseRepository warehouseRepository, BoardGameItemRepository boardGameItemRepository) {
        this.warehouseRepository = warehouseRepository;
        this.boardGameItemRepository = boardGameItemRepository;
    }

    @Transactional
    public Warehouse createWarehouse(String name) {
        if (warehouseRepository.existsByName(name)) {
            throw new WarehouseAlreadyExists();
        }

        Warehouse warehouse = new Warehouse(name);
        return warehouseRepository.save(warehouse);
    }
}
