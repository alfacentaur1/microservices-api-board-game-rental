package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.BOARD_GAME_STATE;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Deprecated
public class BoardGameItemInfo {
    private BOARD_GAME_STATE boardGameState;
    private int serialNumber;

    public BoardGameItemInfo(BoardGameItem item) {
        this.boardGameState = item.getBoardGameState();
        this.serialNumber = item.getSerialNumber();
    }
}
