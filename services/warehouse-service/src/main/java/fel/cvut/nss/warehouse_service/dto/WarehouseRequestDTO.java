package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.model.Warehouse;

import java.util.List;

/**
 * Request data used for creating or updating warehouse information.
 *
 * @param id warehouse identifier
 * @param name warehouse name
 * @param addressDTO warehouse address
 * @param boardGameItemIds identifiers of board game items assigned to the warehouse
 *
 * @author Matěj Kovařík
 */
public record WarehouseRequestDTO (
        Long id,
        String name,
        AddressDTO addressDTO,
        List<Long> boardGameItemIds
) {
    /**
     * Converts this request to a warehouse entity.
     *
     * @param boardGameItems board game item entities assigned to the warehouse
     * @return warehouse entity with request data
     */
    public Warehouse toEntity(List<BoardGameItem> boardGameItems) {
        return new Warehouse(id, name, addressDTO.toEntity(), boardGameItems);
    }
}
