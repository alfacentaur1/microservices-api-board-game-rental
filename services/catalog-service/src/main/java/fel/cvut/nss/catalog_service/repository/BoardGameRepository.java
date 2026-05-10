package fel.cvut.nss.catalog_service.repository;

import fel.cvut.nss.catalog_service.model.BoardGame;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
/**
 * Repository for catalog board games.
 */
public interface BoardGameRepository extends JpaRepository<BoardGame, Long> {
}
