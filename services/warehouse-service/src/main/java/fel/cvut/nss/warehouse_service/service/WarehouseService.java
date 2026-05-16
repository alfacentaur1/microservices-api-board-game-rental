package fel.cvut.nss.warehouse_service.service;

import fel.cvut.nss.warehouse_service.client.CatalogServiceClient;
import fel.cvut.nss.warehouse_service.client.LoanServiceClient;
import fel.cvut.nss.warehouse_service.dto.BoardGameCategoryRequestDTO;
import fel.cvut.nss.warehouse_service.dto.BoardGameLoanRequestDTO;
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

/**
 * Provides warehouse and board game item business operations.
 *
 * @author Matěj Kovařík
 */
@Log
@Service
public class WarehouseService implements WarehouseServiceInterface {
    private final WarehouseRepository warehouseRepository;
    private final BoardGameItemRepository boardGameItemRepository;
    private final CatalogServiceClient catalogServiceClient;
    private final LoanServiceClient loanServiceClient;

    /**
     * Creates a warehouse service with required repositories and service clients.
     *
     * @param warehouseRepository repository for warehouse entities
     * @param boardGameItemRepository repository for board game item entities
     * @param catalogServiceClient client used to validate catalog data
     * @param loanServiceClient client used to validate loan data
     */
    @Autowired
    public WarehouseService(WarehouseRepository warehouseRepository,
                            BoardGameItemRepository boardGameItemRepository,
                            CatalogServiceClient catalogServiceClient,
                            LoanServiceClient loanServiceClient
    ) {
        this.warehouseRepository = warehouseRepository;
        this.boardGameItemRepository = boardGameItemRepository;
        this.catalogServiceClient = catalogServiceClient;
        this.loanServiceClient = loanServiceClient;
    }


    /**
     * Finds a warehouse by identifier.
     *
     * @param id warehouse identifier
     * @return found warehouse entity
     * @throws ObjectNotFoundException when no warehouse exists for the identifier
     */
    @Transactional(readOnly = true)
    public Warehouse getWarehouse(Long id) {
        return warehouseRepository.findById(id).orElseThrow(ObjectNotFoundException::new);
    }

    /**
     * Creates a new warehouse with the given name.
     *
     * @param name warehouse name
     * @return saved warehouse entity
     * @throws WarehouseAlreadyExistsException when a warehouse with the same name already exists
     */
    @Transactional
    public Warehouse createWarehouse(String name) {
        if (warehouseRepository.existsByName(name)) {
            throw new WarehouseAlreadyExistsException();
        }

        Warehouse warehouse = new Warehouse(name);
        return warehouseRepository.save(warehouse);
    }


    /**
     * Saves changes to an existing warehouse entity.
     *
     * @param warehouse warehouse entity to save
     */
    @Transactional
    public void updateWarehouse(Warehouse warehouse) {
        warehouseRepository.save(warehouse);
    }

    /**
     * Returns board game items stored in the selected warehouse.
     *
     * @param warehouseId is selected warehouses id which results belongs
     * @return items in selected warehouse
     */
    @Transactional(readOnly = true)
    @Cacheable("boardGameItems")
    public List<BoardGameItem> getFilteredBoardGameItems(Long warehouseId) {
        return boardGameItemRepository.findAll().stream()
                .filter(bgi -> bgi.getWarehouse().getId().equals(warehouseId))
                .toList();
    }

    /**
     * Adds a board game item and optionally validates related external records.
     *
     * @param boardGameItem is item to be saved
     * @param checkServices if catalog service has this type of board game, for unit tests type false
     * @return saved item
     */
    @Transactional(propagation = Propagation.REQUIRED)
    @Cacheable("boardGameItems")
    public BoardGameItem addItem(BoardGameItem boardGameItem, boolean checkServices) {
        if (boardGameItemRepository.findAll().stream().anyMatch(it -> Objects.equals(it.getSerialNumber(), boardGameItem.getSerialNumber()))) {
            throw new ItemAlreadyExistsException();
        }

        //category exists => no exception there
        if (checkServices) {
            BoardGameCategoryRequestDTO catalogDTO = catalogServiceClient.getCategory(boardGameItem.getCatalogGameId());
            BoardGameLoanRequestDTO requestDTO = loanServiceClient.getBoardGameLoan(boardGameItem.getLoanGameId());
        }

        warehouseRepository.findById(boardGameItem.getWarehouse().getId()).orElseThrow(ObjectNotFoundException::new).addBoardGameItem(boardGameItem);
        return boardGameItemRepository.save(boardGameItem);
    }


    /**
     * Finds a board game item by identifier.
     *
     * @param id board game item identifier
     * @return found board game item entity
     * @throws ObjectNotFoundException when no item exists for the identifier
     */
    @Transactional(readOnly = true)
    public BoardGameItem getItem(Long id) {
        return boardGameItemRepository.findById(id).orElseThrow(ObjectNotFoundException::new);
    }


    /**
     * Deletes a board game item by identifier.
     *
     * @param id board game item identifier
     * @throws ObjectNotFoundException when no item exists for the identifier
     */
    @Transactional
    @CacheEvict(value = "boardGameItems", allEntries = true)
    public void deleteItem(Long id) {
        if (!boardGameItemRepository.existsById(id)) throw new ObjectNotFoundException();
        boardGameItemRepository.deleteById(id);
    }
}
