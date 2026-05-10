package fel.cvut.nss.catalog_service.repository;

import fel.cvut.nss.catalog_service.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
/**
 * Repository for catalog categories.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
    /**
     * Checks whether a category with the given name already exists.
     *
     * @param name category name
     * @return true when a matching category exists
     */
    Boolean existsByName(String name);
}
