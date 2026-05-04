package fel.cvut.nss.warehouse_service.repository;

import fel.cvut.nss.warehouse_service.model.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for warehouse persistence operations.
 *
 * @author Matěj Kovařík
 */
@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    /**
     * Checks whether a warehouse with the given name exists.
     *
     * @param name warehouse name
     * @return true when a matching warehouse exists
     */
    Boolean existsByName(String name);
}
