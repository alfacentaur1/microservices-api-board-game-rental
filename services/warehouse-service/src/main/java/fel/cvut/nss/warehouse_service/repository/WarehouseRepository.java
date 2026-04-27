package fel.cvut.nss.warehouse_service.repository;

import fel.cvut.nss.warehouse_service.model.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    Boolean existsByName(String name);
}
