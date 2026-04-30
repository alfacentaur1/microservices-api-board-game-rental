package fel.cvut.nss.warehouse_service;

import fel.cvut.nss.warehouse_service.exception.ObjectNotFoundException;
import fel.cvut.nss.warehouse_service.model.Address;
import fel.cvut.nss.warehouse_service.model.BoardGameItem;
import fel.cvut.nss.warehouse_service.model.Warehouse;
import fel.cvut.nss.warehouse_service.repository.WarehouseRepository;
import fel.cvut.nss.warehouse_service.service.WarehouseService;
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
     * no external connection
     */
    @Test
    public void testWarehouseItems() {
        Warehouse w1 = wS.createWarehouse("w1");
        Warehouse w2WithNotNullId = new Warehouse(5L, "w2WithNotNullId", new Address(), List.of());
        Warehouse w2WithNullId = new Warehouse(5L, "w2WithNullId", new Address(), List.of());
        BoardGameItem bgi1 = new BoardGameItem(null, NEW, rand.nextInt(1, 1000), w1, 0L, 0L);
        wS.addItem(bgi1, false);
        assertEquals(bgi1, wS.getItem(bgi1.getId()));

        BoardGameItem bgi2WithNotNullId = new BoardGameItem(null, NEW, rand.nextInt(1, 1000), w2WithNotNullId, 0L, 0L);
        assertThrowsExactly(ObjectNotFoundException.class, () -> wS.addItem(bgi2WithNotNullId, false));

        BoardGameItem bgi2WithNullId = new BoardGameItem(null, NEW, rand.nextInt(1, 1000), w2WithNullId, 0L, 0L);
        assertThrows(Exception.class, () -> wS.addItem(bgi2WithNullId, false));


        //delete item, but warehouse still exists:
        wS.deleteItem(bgi1.getId());
        assertThrowsExactly(ObjectNotFoundException.class, () -> wS.getItem(bgi1.getId()));
        assertEquals(w1, wS.getWarehouse(w1.getId()));
    }
}
