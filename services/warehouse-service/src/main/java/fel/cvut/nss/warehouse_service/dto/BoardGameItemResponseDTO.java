package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.BOARD_GAME_STATE;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;

public record BoardGameItemResponseDTO (
        BOARD_GAME_STATE boardGameState,
        int serialNumber,
        Long warehouseId
) {
    public BoardGameItemResponseDTO(BoardGameItem boardGameItem) {
        this(boardGameItem.getBoardGameState(),  boardGameItem.getSerialNumber(), boardGameItem.getWarehouse().getId());
    }
}
