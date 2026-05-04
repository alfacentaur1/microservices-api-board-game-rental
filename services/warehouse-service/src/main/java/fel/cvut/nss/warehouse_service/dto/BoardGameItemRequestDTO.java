package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.BOARD_GAME_STATE;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.model.Warehouse;

/**
 * Request data used for creating or updating a board game item.
 *
 * @param id item identifier
 * @param boardGameState physical state of the item
 * @param serialNumber unique serial number of the item
 * @param warehouseId identifier of the warehouse that stores the item
 * @param catalogGameId identifier of the catalog board game category
 * @param loanGameId identifier of the related loan record
 *
 * @author Matěj Kovařík
 */
public record BoardGameItemRequestDTO (
        Long id,
        BOARD_GAME_STATE boardGameState,
        Integer serialNumber,
        Long warehouseId,
        Long catalogGameId,
        Long loanGameId
) {
    /**
     * Converts this request to a board game item entity.
     *
     * @param warehouse warehouse entity assigned to the item
     * @return board game item entity with request data
     */
    public BoardGameItem toEntity(Warehouse warehouse) {
        return new BoardGameItem(id, boardGameState, serialNumber, warehouse, catalogGameId, loanGameId);
    }

    /**
     * Creates request data from a board game item entity.
     *
     * @param boardGameItem entity to convert
     */
    public BoardGameItemRequestDTO(BoardGameItem boardGameItem) {
        this(
                boardGameItem.getId(),
                boardGameItem.getBoardGameState(),
                boardGameItem.getSerialNumber(),
                boardGameItem.getWarehouse().getId(),
                boardGameItem.getCatalogGameId(),
                boardGameItem.getLoanGameId()
        );
    }
}
