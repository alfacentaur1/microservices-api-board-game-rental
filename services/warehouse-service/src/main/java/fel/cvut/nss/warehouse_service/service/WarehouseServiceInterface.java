package fel.cvut.nss.warehouse_service.service;

import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.model.Warehouse;

import java.util.List;

/**
 * Service interface for warehouse and board game item operations.
 * Defines contract for warehouse management and inventory operations.
 */
public interface WarehouseServiceInterface {

    /**
     * Finds a warehouse by identifier.
     *
     * @param id warehouse identifier
     * @return found warehouse entity
     */
    Warehouse getWarehouse(Long id);

    /**
     * Creates a new warehouse with the given name.
     *
     * @param name warehouse name
     * @return saved warehouse entity
     */
    Warehouse createWarehouse(String name);

    /**
     * Saves changes to an existing warehouse entity.
     *
     * @param warehouse warehouse entity to save
     */
    void updateWarehouse(Warehouse warehouse);

    /**
     * Returns board game items stored in the selected warehouse.
     *
     * @param warehouseId is selected warehouses id which results belongs
     * @return items in selected warehouse
     */
    List<BoardGameItem> getFilteredBoardGameItems(Long warehouseId);

    /**
     * Adds a board game item and optionally validates related external records.
     *
     * @param boardGameItem is item to be saved
     * @param checkServices if catalog service has this type of board game, for unit tests type false
     * @return saved item
     */
    BoardGameItem addItem(BoardGameItem boardGameItem, boolean checkServices);

    /**
     * Finds a board game item by identifier.
     *
     * @param id board game item identifier
     * @return found board game item entity
     */
    BoardGameItem getItem(Long id);

    /**
     * Deletes a board game item by identifier.
     *
     * @param id board game item identifier
     */
    void deleteItem(Long id);
}

