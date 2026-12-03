package it.uniroma2.ispw.slotwave;

import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryDAOFactory;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.Resource;
import it.uniroma2.ispw.slotwave.model.Role;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.Tenant;
import it.uniroma2.ispw.slotwave.model.User;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

// Responsible: Matteo Cestra
public final class TestFixtures {
    public static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 8, 0);
    public static final String UNUSED_HASH = "pbkdf2$1$AA==$AA==";

    private TestFixtures() {
    }

    public static final class MovableClock extends Clock {
        private Instant instant = NOW.toInstant(ZoneOffset.UTC);

        public void advance(Duration d) {
            instant = instant.plus(d);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }

    public static DAOFactory initContext(MovableClock clock) {
        DAOFactory factory = new InMemoryDAOFactory();
        AppContext.init(factory, clock);
        factory.getTenantDAO().save(new Tenant("t1", "Biblioteca"));
        return factory;
    }

    public static User user(DAOFactory factory, String id, int priority) {
        User u = new User(id, id + "@test.it", "User " + id, UNUSED_HASH, Role.USER, null, priority);
        factory.getUserDAO().save(u);
        return u;
    }

    public static Resource resource(DAOFactory factory, PolicyType policy, int windowMinutes) {
        Resource r = new Resource("r1", "t1", "Sala A", "Library seat", policy, windowMinutes);
        factory.getResourceDAO().save(r);
        return r;
    }

    public static Slot slot(DAOFactory factory, String id, int hoursFromNow, int capacity) {
        LocalDateTime start = NOW.plusHours(hoursFromNow);
        Slot s = new Slot(id, "r1", start, start.plusHours(2), capacity);
        factory.getSlotDAO().save(s);
        return s;
    }
}
