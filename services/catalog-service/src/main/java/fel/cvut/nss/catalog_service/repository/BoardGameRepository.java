package fel.cvut.nss.catalog_service.repository;

import fel.cvut.nss.catalog_service.Model.BoardGame;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
/**
 * @author Matěj Kovařík
 */
public interface BoardGameRepository extends JpaRepository<BoardGame, Long> {
}
