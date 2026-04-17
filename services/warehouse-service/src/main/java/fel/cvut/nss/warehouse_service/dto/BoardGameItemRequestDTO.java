package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.BOARD_GAME_STATE;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.model.Warehouse;

public record BoardGameItemRequestDTO (
        Long id,
        BOARD_GAME_STATE boardGameState,
        int serialNumber,
        Long warehouseId
) {
    public BoardGameItem toEntity(Warehouse warehouse) {
        return new BoardGameItem(id, boardGameState, serialNumber, warehouse);
    }

    public BoardGameItemRequestDTO(BoardGameItem boardGameItem) {
        this(boardGameItem.getId(), boardGameItem.getBoardGameState(), boardGameItem.getSerialNumber(), boardGameItem.getWarehouse().getId());
    }
}
