package fel.cvut.nss.warehouse_service.service;

import fel.cvut.nss.warehouse_service.client.CatalogServiceClient;
import fel.cvut.nss.warehouse_service.dto.BoardGameCategoryRequestDTO;
import fel.cvut.nss.warehouse_service.exception.*;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.model.Warehouse;
import fel.cvut.nss.warehouse_service.repository.BoardGameItemRepository;
import fel.cvut.nss.warehouse_service.repository.WarehouseRepository;
import lombok.extern.java.Log;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Log
@Service
public class WarehouseService {
    private final WarehouseRepository warehouseRepository;
    private final BoardGameItemRepository boardGameItemRepository;
    private final CatalogServiceClient catalogServiceClient;

    @Autowired
    public WarehouseService(WarehouseRepository warehouseRepository,
                            BoardGameItemRepository boardGameItemRepository,
                            CatalogServiceClient catalogServiceClient
    ) {
        this.warehouseRepository = warehouseRepository;
        this.boardGameItemRepository = boardGameItemRepository;
        this.catalogServiceClient = catalogServiceClient;
    }


    @Transactional(readOnly = true)
    public Warehouse getWarehouse(Long id) {
        return warehouseRepository.findById(id).orElseThrow(ObjectNotFoundException::new);
    }

    @Transactional
    public Warehouse createWarehouse(String name) {
        if (warehouseRepository.existsByName(name)) {
            throw new WarehouseAlreadyExistsException();
        }

        Warehouse warehouse = new Warehouse(name);
        return warehouseRepository.save(warehouse);
    }


    @Transactional
    public void updateWarehouse(Warehouse warehouse) {
        warehouseRepository.save(warehouse);
    }

    @Transactional(readOnly = true)
    @Cacheable("boardGameItems")
    public List<BoardGameItem> getFilteredBoardGameItems(Long warehouseId) {
        return boardGameItemRepository.findAll().stream()
                .filter(bgi -> bgi.getWarehouse().getId().equals(warehouseId))
                .toList();
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @CacheEvict(value = "boardGameItems", allEntries = true)
    public BoardGameItem addItem(BoardGameItem boardGameItem, boolean checkCategory) {
        if (boardGameItemRepository.findAll().stream().anyMatch(it -> Objects.equals(it.getSerialNumber(), boardGameItem.getSerialNumber()))) {
            throw new ItemAlreadyExistsException();
        }

        //category exists => no exception there
        if (checkCategory) {
            BoardGameCategoryRequestDTO dto = catalogServiceClient.getCategory(boardGameItem.getCatalogGameId());
        }

        warehouseRepository.findById(boardGameItem.getWarehouse().getId()).orElseThrow(ObjectNotFoundException::new).addBoardGameItem(boardGameItem);
        return boardGameItemRepository.save(boardGameItem);
    }


    @Transactional(readOnly = true)
    public BoardGameItem getItem(Long id) {
        return boardGameItemRepository.findById(id).orElseThrow(ObjectNotFoundException::new);
    }


    @Transactional
    @CacheEvict(value = "boardGameItems", allEntries = true)
    public void deleteItem(Long id) {
        if (!boardGameItemRepository.existsById(id)) throw new ObjectNotFoundException();
        boardGameItemRepository.deleteById(id);
    }
}
