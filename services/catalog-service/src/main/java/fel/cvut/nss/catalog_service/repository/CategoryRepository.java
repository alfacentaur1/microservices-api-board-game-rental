package fel.cvut.nss.catalog_service.repository;

import fel.cvut.nss.catalog_service.Model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
/**
 * @author Matěj Kovařík
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Boolean existsByName(String name);
}
