package it.uniroma2.ispw.slotwave.config;

import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.DAOException;
import it.uniroma2.ispw.slotwave.model.Booking;
import it.uniroma2.ispw.slotwave.model.BookingState;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.Resource;
import it.uniroma2.ispw.slotwave.model.Role;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.Tenant;
import it.uniroma2.ispw.slotwave.model.User;
import it.uniroma2.ispw.slotwave.util.Ids;
import it.uniroma2.ispw.slotwave.util.PasswordHasher;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public final class DataSeeder {
    private static final int DAYS = 5;
    private static final int SLOT_HOURS = 2;
    private static final List<Integer> START_HOURS = List.of(9, 11, 14, 16);
    private static final int USER_FIELDS = 6;

    private DataSeeder() {
    }

    public static void seedIfEmpty(DAOFactory factory, Clock clock) {
        if (!factory.getUserDAO().findAll().isEmpty()) {
            return;
        }
        Tenant library = new Tenant(Ids.newId(), "Biblioteca Centrale");
        Tenant rental = new Tenant(Ids.newId(), "CityCar Rent");
        factory.getTenantDAO().save(library);
        factory.getTenantDAO().save(rental);
        Map<String, String> tenantByKey = Map.of("library", library.getId(), "rental", rental.getId());
        List<User> users = loadUsers(tenantByKey);
        users.forEach(factory.getUserDAO()::save);

        LocalDate first = LocalDate.now(clock).plusDays(1);
        Resource roomA = resource(factory, library, "Sala lettura A", "Library seat", PolicyType.FIFO);
        Resource roomB = resource(factory, library, "Sala lettura B", "Library seat", PolicyType.PRIORITY_SCORE);
        Resource groups = resource(factory, library, "Aula studio gruppi", "Study room", PolicyType.NEAREST_SLOT);
        Resource car = resource(factory, rental, "Fiat Panda - AB123CD", "Rental car", PolicyType.FIFO);
        Slot firstFullSlot = slots(factory, roomA, first, 1);
        slots(factory, roomB, first, 2);
        slots(factory, groups, first, 1);
        slots(factory, car, first, 1);

        users.stream().filter(u -> u.getRole() == Role.USER).reduce((a, b) -> b).ifPresent(u ->
                factory.getBookingDAO().save(new Booking(Ids.newId(), u.getId(), firstFullSlot.getId(),
                        LocalDateTime.now(clock), BookingState.CONFIRMED)));
    }

    private static Resource resource(DAOFactory factory, Tenant tenant, String name, String type, PolicyType policy) {
        Resource r = new Resource(Ids.newId(), tenant.getId(), name, type, policy, Resource.DEFAULT_CONFIRMATION_MINUTES);
        factory.getResourceDAO().save(r);
        return r;
    }

    private static Slot slots(DAOFactory factory, Resource resource, LocalDate first, int capacity) {
        Slot firstSlot = null;
        for (int d = 0; d < DAYS; d++) {
            for (int hour : START_HOURS) {
                LocalDateTime start = first.plusDays(d).atTime(LocalTime.of(hour, 0));
                Slot s = new Slot(Ids.newId(), resource.getId(), start, start.plusHours(SLOT_HOURS), capacity);
                factory.getSlotDAO().save(s);
                if (firstSlot == null) {
                    firstSlot = s;
                }
            }
        }
        return firstSlot;
    }

    private static List<User> loadUsers(Map<String, String> tenantByKey) {
        try (InputStream in = DataSeeder.class.getResourceAsStream("/seed-users.csv")) {
            if (in == null) {
                throw new DAOException("seed-users.csv not found on the classpath");
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            return reader.lines()
                    .filter(l -> !l.isBlank() && !l.startsWith("#"))
                    .map(l -> toUser(l, tenantByKey))
                    .toList();
        } catch (IOException e) {
            throw new DAOException("Cannot read seed-users.csv", e);
        }
    }

    private static User toUser(String line, Map<String, String> tenantByKey) {
        String[] f = line.split(";");
        if (f.length != USER_FIELDS) {
            throw new DAOException("Malformed line in seed-users.csv: " + line);
        }
        Role role = Role.valueOf(f[3].trim());
        String tenantId = role == Role.ADMIN ? tenantByKey.get(f[4].trim()) : null;
        return new User(Ids.newId(), f[0].trim(), f[1].trim(), PasswordHasher.hash(f[2].trim().toCharArray()), role, tenantId,
                Integer.parseInt(f[5].trim()));
    }
}
