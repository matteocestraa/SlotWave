package it.uniroma2.ispw.slotwave.dao;

import it.uniroma2.ispw.slotwave.TestFixtures;
import it.uniroma2.ispw.slotwave.dao.file.FileDAOFactory;
import it.uniroma2.ispw.slotwave.exception.DAOException;
import it.uniroma2.ispw.slotwave.model.Notification;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.Resource;
import it.uniroma2.ispw.slotwave.model.Role;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.Tenant;
import it.uniroma2.ispw.slotwave.model.UnassignedSlotLog;
import it.uniroma2.ispw.slotwave.model.User;
import it.uniroma2.ispw.slotwave.model.WaitlistEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsible: Matteo Cestra
class FileDAOFactoryTest {
    private static final LocalDateTime T = TestFixtures.NOW;

    @TempDir
    Path folder;

    @Test
    void everyEntityIsStillThereAfterReopeningTheFolder() {
        DAOFactory first = new FileDAOFactory(folder);
        first.getTenantDAO().save(new Tenant("t1", "Biblioteca"));
        first.getUserDAO().save(new User("u1", "u1@test.it", "Utente", TestFixtures.UNUSED_HASH, Role.USER, null, 0));
        first.getResourceDAO().save(new Resource("r1", "t1", "Sala A", "Library seat", PolicyType.FIFO, 30));
        first.getSlotDAO().save(new Slot("s1", "r1", T, T.plusHours(2), 1));
        first.getWaitlistDAO().save(new WaitlistEntry("w1", "u1", "s1", T));
        first.getNotificationDAO().save(new Notification("n1", "u1", "Ciao", T, false));
        first.getUnassignedSlotLogDAO().save(new UnassignedSlotLog("l1", "t1", "s1", T, "Nessun candidato"));

        DAOFactory reopened = new FileDAOFactory(folder);
        assertEquals("Biblioteca", reopened.getTenantDAO().findById("t1").orElseThrow().getName());
        assertTrue(reopened.getUserDAO().findById("u1").isPresent());
        assertEquals(1, reopened.getResourceDAO().findByTenant("t1").size());
        assertEquals(1, reopened.getSlotDAO().findByResource("r1").size());
        assertEquals(1, reopened.getWaitlistDAO().findByUser("u1").size());
        assertEquals(1, reopened.getNotificationDAO().findByUser("u1").size());
        assertEquals(1, reopened.getUnassignedSlotLogDAO().findByTenant("t1").size());
        assertTrue(reopened.getBookingDAO().findByUser("u1").isEmpty());
    }

    @Test
    void aCorruptedDataFileIsReportedAsAPersistenceError() throws IOException {
        Files.writeString(folder.resolve("users.dat"), "not a serialized map");
        assertThrows(DAOException.class, () -> new FileDAOFactory(folder));
    }
}
