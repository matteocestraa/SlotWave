package it.uniroma2.ispw.slotwave.config;

import it.uniroma2.ispw.slotwave.TestFixtures.MovableClock;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryDAOFactory;
import it.uniroma2.ispw.slotwave.model.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Responsible: Matteo Cestra
class DataSeederTest {
    @Test
    void emptyStorageIsFilledOnceWithTheSampleData() {
        DAOFactory factory = new InMemoryDAOFactory();
        MovableClock clock = new MovableClock();

        DataSeeder.seedIfEmpty(factory, clock);
        DataSeeder.seedIfEmpty(factory, clock);

        assertEquals(2, factory.getTenantDAO().findAll().size());
        assertEquals(5, factory.getUserDAO().findAll().size());
        assertEquals(2, factory.getUserDAO().findAll().stream().filter(u -> u.getRole() == Role.ADMIN).count());
        assertEquals(4, factory.getResourceDAO().findAll().size());
        assertEquals(1, factory.getUserDAO().findAll().stream()
                .mapToInt(u -> factory.getBookingDAO().findByUser(u.getId()).size()).sum());
        String roomA = factory.getResourceDAO().findAll().get(0).getId();
        assertEquals(20, factory.getSlotDAO().findByResource(roomA).size());
    }
}
