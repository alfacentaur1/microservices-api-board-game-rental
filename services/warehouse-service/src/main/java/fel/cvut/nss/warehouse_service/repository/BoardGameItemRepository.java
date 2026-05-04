package fel.cvut.nss.warehouse_service.repository;

import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for board game item persistence operations.
 *
 * @author Matěj Kovařík
 */
@Repository
public interface BoardGameItemRepository extends JpaRepository<BoardGameItem, Long> {

}
