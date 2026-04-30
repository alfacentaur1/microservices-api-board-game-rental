package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.BOARD_GAME_STATE;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.model.Warehouse;

public record BoardGameItemRequestDTO (
        Long id,
        BOARD_GAME_STATE boardGameState,
        Integer serialNumber,
        Long warehouseId,
        Long catalogGameId,
        Long loanGameId
) {
    public BoardGameItem toEntity(Warehouse warehouse) {
        return new BoardGameItem(id, boardGameState, serialNumber, warehouse, catalogGameId, loanGameId);
    }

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
