package fel.cvut.nss.warehouse_service.repository;

import fel.cvut.nss.warehouse_service.model.Warehouse;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests warehouse repository persistence operations.
 *
 * @author Matěj Kovařík
 */
@SpringBootTest
@Transactional
@AutoConfigureTestEntityManager
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class WarehouseRepositoryTest {
    @Autowired
    private WarehouseRepository wR;

    private final static String NAME = "name";

    /**
     * Verifies that a saved warehouse can be found by id and name.
     */
    @Test
    void findTest() {
        Warehouse warehouse = wR.save(new Warehouse(NAME));
        assertTrue(wR.findById(warehouse.getId()).isPresent());
        assertTrue(wR.existsByName(NAME));
        assertEquals(1, wR.findAll().size());
    }


    /**
     * Verifies saving, listing, and deleting multiple warehouses.
     */
    @Test
    void findAllTest() {
        Warehouse wh1 = new Warehouse(NAME + "1");
        Warehouse wh2 = new Warehouse(NAME + "2");
        Warehouse wh3 = new Warehouse(NAME + "3");
        Warehouse wh4 = new Warehouse(NAME + "4");
        Warehouse sebeksWh = new Warehouse(NAME + "666");

        final List<Warehouse> warehouseList = List.of(wh1, wh2, wh3, wh4);
        final List<Warehouse> completeWarehouseList = List.of(wh1, wh2, wh3, wh4, sebeksWh);

        wR.saveAll(warehouseList);
        assertEquals(warehouseList, wR.findAll());

        wR.save(sebeksWh);
        assertEquals(completeWarehouseList, wR.findAll(), "It does not depend if warehouse is added as list or as single entity.");

        wR.save(sebeksWh);
        wR.delete(sebeksWh);
        assertEquals(warehouseList, wR.findAll(), "Deleted warehouse should be in repository.");
    }
}
