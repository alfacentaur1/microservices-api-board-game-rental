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

    @Transactional(readOnly = true)
    public Warehouse getWarehouse(Long id) {
        return warehouseRepository.findById(id).orElseThrow(ObjectNotFoundException::new);
    }

    @Transactional
    public Warehouse createWarehouse(String name) {
        if (warehouseRepository.existsByName(name)) {
            throw new WarehouseAlreadyExists();
        }

        Warehouse warehouse = new Warehouse(name);
        return warehouseRepository.save(warehouse);
    }


    @Transactional
    public boolean updateWarehouse(Warehouse warehouse) {
        try {
            warehouseRepository.save(warehouse);
            return true;
        }
        catch (DataAccessException e) {
            return false;
        }
    }

    @Transactional(readOnly = true)
    public List<BoardGameItem> getFilteredBoardGameItems(Long warehouseId) {
        return boardGameItemRepository.findAll().stream()
                .filter(bgi -> bgi.getWarehouse().getId().equals(warehouseId))
                .toList();
    }

    @Transactional
    public BoardGameItem addItem(BoardGameItem boardGameItem) {
        if (boardGameItemRepository.existsById(boardGameItem.getId()) ||
                boardGameItemRepository.findAll().stream().anyMatch(it -> it.getSerialNumber() == boardGameItem.getSerialNumber())) {
            throw new ItemAlreadyExists();
        }

        return boardGameItemRepository.save(boardGameItem);
    }


    @Transactional(readOnly = true)
    public BoardGameItem getItem(Long id) {
        return boardGameItemRepository.findById(id).orElseThrow(ObjectNotFoundException::new);
    }


    @Transactional
    public void deleteItem(Long id) {
        if (!boardGameItemRepository.existsById(id)) throw new ObjectNotFoundException();
        boardGameItemRepository.deleteById(id);
    }
}
