package fel.cvut.nss.warehouse_service.service;

import fel.cvut.nss.warehouse_service.exception.ObjectNotFoundException;
import fel.cvut.nss.warehouse_service.model.Address;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.model.Warehouse;
import fel.cvut.nss.warehouse_service.repository.WarehouseRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Random;

import static fel.cvut.nss.warehouse_service.model.BOARD_GAME_STATE.NEW;
import static org.junit.jupiter.api.Assertions.*;


/**
 * Tests warehouse service operations.
 *
 * @author Matěj Kovařík
 */
@SpringBootTest
@Transactional
@AutoConfigureTestEntityManager
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class WarehouseInfoServiceTest {

    private final Random rand = new Random();

    @Autowired
    private WarehouseService wS;

    @Autowired
    private WarehouseRepository wR;

    /**
     * Verifies warehouse creation, lookup, repository count, and update behavior.
     */
    @Test
    public void testWarehouseInfo() {
        Warehouse w1 = wS.createWarehouse("w1");
        Warehouse w2 = wS.createWarehouse("w2");

        assertEquals(w1, wS.getWarehouse(w1.getId()));
        assertEquals(w2, wS.getWarehouse(w2.getId()));
        assertNotEquals(wS.getWarehouse(w1.getId()), wS.getWarehouse(w2.getId()));
        assertEquals(2, wR.findAll().size());

        w1.setName(w1.getName() + " updated");
        assertEquals(w1, wS.getWarehouse(w1.getId()));
    }

    /**
     * Verifies item creation, lookup, invalid warehouse handling, and deletion without external service checks.
     */
    @Test
    public void testWarehouseItems() {
        Warehouse w1 = wS.createWarehouse("w1");
        Warehouse w2WithNotNullId = new Warehouse(5L, "w2WithNotNullId", new Address(), List.of());
        Warehouse w3WithNullId = new Warehouse(null, "w3WithNullId", new Address(), List.of());

        BoardGameItem item1 = new BoardGameItem(null, NEW, rand.nextInt(1, 1000), w1, 0L, 0L);
        wS.addItem(item1, false);
        assertEquals(item1, wS.getItem(item1.getId()));

        BoardGameItem item2WithNotNullId = new BoardGameItem(null, NEW, rand.nextInt(1, 1000), w2WithNotNullId, 0L, 0L);
        assertThrowsExactly(ObjectNotFoundException.class, () -> wS.addItem(item2WithNotNullId, false), "Item cannot be in non-existing warehouse.");

        BoardGameItem item3WithNullId = new BoardGameItem(null, NEW, rand.nextInt(1, 1000), w3WithNullId, 0L, 0L);
        assertThrows(Exception.class, () -> wS.addItem(item3WithNullId, false), "Item cannot be in non-existing warehouse especially when warehouse has null id.");


        //delete item, but warehouse still exists:
        wS.deleteItem(item1.getId());
        assertThrowsExactly(ObjectNotFoundException.class, () -> wS.getItem(item1.getId()));
        assertEquals(w1, wS.getWarehouse(w1.getId()), "Deleting item does not impact rest of warehouse.");
    }
}
