package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.BOARD_GAME_STATE;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;

public record BoardGameItemResponseDTO (
        BOARD_GAME_STATE boardGameState,
        Integer serialNumber,
        Long warehouseId,
        Long catalogGameId,
        Long loanGameId
) {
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
