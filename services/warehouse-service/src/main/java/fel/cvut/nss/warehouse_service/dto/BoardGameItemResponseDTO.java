package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.BOARD_GAME_STATE;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;

/**
 * Response data describing a single board game item stored in a warehouse.
 *
 * @param boardGameState physical state of the item
 * @param serialNumber unique serial number of the item
 * @param warehouseId identifier of the warehouse that stores the item
 * @param catalogGameId identifier of the catalog board game category
 * @param loanGameId identifier of the related loan record
 *
 * @author Matěj Kovařík
 */
public record BoardGameItemResponseDTO (
        BOARD_GAME_STATE boardGameState,
        Integer serialNumber,
        Long warehouseId,
        Long catalogGameId,
        Long loanGameId
) {
    /**
     * Creates response data from a board game item entity.
     *
     * @param boardGameItem entity to convert
     */
    public BoardGameItemResponseDTO(BoardGameItem boardGameItem) {
        this(
                boardGameItem.getBoardGameState(),
                boardGameItem.getSerialNumber(),
                boardGameItem.getWarehouse().getId(),
                boardGameItem.getCatalogGameId(),
                boardGameItem.getLoanGameId()
        );
    }
}
