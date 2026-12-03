package it.uniroma2.ispw.slotwave.dao;

import it.uniroma2.ispw.slotwave.dao.file.FileBookingDAO;
import it.uniroma2.ispw.slotwave.model.Booking;
import it.uniroma2.ispw.slotwave.model.BookingState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsible: Matteo Cestra
class FileBookingDAOTest {
    @TempDir
    Path folder;

    @Test
    void savedBookingsAreReadBackByANewInstance() {
        LocalDateTime t = LocalDateTime.of(2026, 12, 1, 10, 0);
        new FileBookingDAO(folder).save(new Booking("b1", "u1", "s1", t, BookingState.CONFIRMED));
        new FileBookingDAO(folder).save(new Booking("b2", "u2", "s1", t.plusMinutes(1), BookingState.CONFIRMED));

        BookingDAO reopened = new FileBookingDAO(folder);
        assertEquals(2, reopened.findBySlot("s1").size());
        assertEquals("u2", reopened.findById("b2").orElseThrow().getUserId());
    }

    @Test
    void savingAnExistingBookingUpdatesItsState() {
        FileBookingDAO dao = new FileBookingDAO(folder);
        Booking b = new Booking("b1", "u1", "s1", LocalDateTime.of(2026, 12, 1, 10, 0), BookingState.CONFIRMED);
        dao.save(b);
        b.cancel();
        dao.save(b);

        assertEquals(1, dao.findByUser("u1").size());
        assertTrue(dao.findById("b1").map(x -> x.getState() == BookingState.CANCELLED).orElse(false));
    }
}
