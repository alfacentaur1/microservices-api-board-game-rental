package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.Address;
import fel.cvut.nss.warehouse_service.model.Warehouse;

import java.util.List;

/**
 * Response data describing a warehouse and its stored board game items.
 *
 * @param id warehouse identifier
 * @param name warehouse name
 * @param address warehouse address
 * @param boardGameItemsInfo board game items stored in the warehouse
 *
 * @author Matěj Kovařík
 */
public record WarehouseResponseDTO(
        Long id,
        String name,
        Address address,
        List<BoardGameItemResponseDTO> boardGameItemsInfo
) {
    /**
     * Creates response data from a warehouse entity.
     *
     * @param warehouse entity to convert
     */
    public WarehouseResponseDTO (Warehouse warehouse) {
        this(
                warehouse.getId(),
                warehouse.getName(),
                warehouse.getAddress(),
                warehouse.getBoardGameItems().stream()
                        .map(BoardGameItemResponseDTO::new).toList()
        );
    }
}
