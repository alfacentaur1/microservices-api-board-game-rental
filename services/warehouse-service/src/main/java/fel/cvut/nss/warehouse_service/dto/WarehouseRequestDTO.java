package fel.cvut.nss.warehouse_service.dto;

import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.model.Warehouse;

import java.util.List;

public record WarehouseRequestDTO (
        Long id,
        String name,
        AddressDTO addressDTO,
        List<Long> boardGameItemIds
) {
    public Warehouse toEntity(List<BoardGameItem> boardGameItems) {
        return new Warehouse(id, name, addressDTO.toEntity(), boardGameItems);
    }
}