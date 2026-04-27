package fel.cvut.nss.warehouse_service.repository;

import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoardGameItemRepository extends JpaRepository<BoardGameItem, Long> {

}
