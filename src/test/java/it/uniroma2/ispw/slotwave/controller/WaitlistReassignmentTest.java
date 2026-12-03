package it.uniroma2.ispw.slotwave.controller;

import it.uniroma2.ispw.slotwave.TestFixtures;
import it.uniroma2.ispw.slotwave.TestFixtures.MovableClock;
import it.uniroma2.ispw.slotwave.bean.ReservationOutcomeBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.controller.application.CancelBookingController;
import it.uniroma2.ispw.slotwave.controller.application.ReserveSlotController;
import it.uniroma2.ispw.slotwave.controller.application.WaitlistController;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.exception.OfferExpiredException;
import it.uniroma2.ispw.slotwave.model.Booking;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.WaitlistState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsible: Matteo Cestra
class WaitlistReassignmentTest {
    private static final int WINDOW_MINUTES = 30;

    private MovableClock clock;
    private DAOFactory factory;
    private final UserBean anna = new UserBean("anna", "anna@test.it", "Anna", false, null);
    private final UserBean mario = new UserBean("mario", "mario@test.it", "Mario", false, null);
    private final UserBean luca = new UserBean("luca", "luca@test.it", "Luca", false, null);

    @BeforeEach
    void setUp() {
        clock = new MovableClock();
        factory = TestFixtures.initContext(clock);
        TestFixtures.resource(factory, PolicyType.FIFO, WINDOW_MINUTES);
        TestFixtures.slot(factory, "s1", 24, 1);
        TestFixtures.user(factory, "anna", 0);
        TestFixtures.user(factory, "mario", 0);
        TestFixtures.user(factory, "luca", 0);
    }

    private String bookAnnaAndQueue() throws NotFoundException, InvalidInputException {
        ReserveSlotController reserve = new ReserveSlotController();
        String booking = reserve.reserve(anna, "s1").referenceId();
        reserve.reserve(mario, "s1");
        clock.advance(Duration.ofMinutes(1));
        reserve.reserve(luca, "s1");
        return booking;
    }

    @Test
    void cancellationOffersThePlaceAndConfirmationCreatesTheBooking() throws Exception {
        String annaBooking = bookAnnaAndQueue();
        new CancelBookingController().cancel(anna, annaBooking);

        var marioEntry = factory.getWaitlistDAO().findByUser("mario").get(0);
        assertEquals(WaitlistState.OFFERED, marioEntry.getState());

        new WaitlistController().confirmOffer(mario, marioEntry.getId());
        assertTrue(factory.getBookingDAO().findByUser("mario").stream().anyMatch(Booking::isConfirmed));
        assertEquals(WaitlistState.WAITLISTED, factory.getWaitlistDAO().findByUser("luca").get(0).getState());
    }

    @Test
    void expiredOfferIsPassedToTheNextCandidate() throws Exception {
        String annaBooking = bookAnnaAndQueue();
        new CancelBookingController().cancel(anna, annaBooking);
        String marioEntry = factory.getWaitlistDAO().findByUser("mario").get(0).getId();

        clock.advance(Duration.ofMinutes(WINDOW_MINUTES + 1L));
        WaitlistController waitlist = new WaitlistController();
        assertThrows(OfferExpiredException.class, () -> waitlist.confirmOffer(mario, marioEntry));

        assertEquals(WaitlistState.EXPIRED, factory.getWaitlistDAO().findById(marioEntry).orElseThrow().getState());
        assertEquals(WaitlistState.OFFERED, factory.getWaitlistDAO().findByUser("luca").get(0).getState());
    }

    @Test
    void placeWithoutCandidatesIsLeftFreeAndLogged() throws NotFoundException, InvalidInputException {
        ReservationOutcomeBean booked = new ReserveSlotController().reserve(anna, "s1");
        new CancelBookingController().cancel(anna, booked.referenceId());

        assertEquals(1, factory.getUnassignedSlotLogDAO().findByTenant("t1").size());
        assertTrue(new WaitlistController().reassignFreedPlace("s1").isEmpty());
    }
}
