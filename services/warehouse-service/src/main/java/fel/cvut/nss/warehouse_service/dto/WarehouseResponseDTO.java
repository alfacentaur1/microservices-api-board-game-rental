package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.Address;
import fel.cvut.nss.warehouse_service.model.Warehouse;

import java.util.List;

public record WarehouseResponseDTO(
        Long id,
        String name,
        Address address,
        List<BoardGameItemResponseDTO> boardGameItemsInfo
) {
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
