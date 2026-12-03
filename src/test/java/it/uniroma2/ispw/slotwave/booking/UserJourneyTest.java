package it.uniroma2.ispw.slotwave.booking;

import it.uniroma2.ispw.slotwave.TestFixtures;
import it.uniroma2.ispw.slotwave.TestFixtures.MovableClock;
import it.uniroma2.ispw.slotwave.bean.BookingBean;
import it.uniroma2.ispw.slotwave.bean.SearchBean;
import it.uniroma2.ispw.slotwave.bean.SlotBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.bean.WaitlistEntryBean;
import it.uniroma2.ispw.slotwave.controller.application.CancelBookingController;
import it.uniroma2.ispw.slotwave.controller.application.NotificationsController;
import it.uniroma2.ispw.slotwave.controller.application.ReserveSlotController;
import it.uniroma2.ispw.slotwave.controller.application.SearchSlotsController;
import it.uniroma2.ispw.slotwave.controller.application.WaitlistController;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.WaitlistState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsible: Matteo Cestra
class UserJourneyTest {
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
        TestFixtures.slot(factory, "s2", 48, 1);
        TestFixtures.user(factory, "anna", 0);
        TestFixtures.user(factory, "mario", 0);
        TestFixtures.user(factory, "luca", 0);
    }

    private String annaBooksAndOthersQueue() throws NotFoundException, InvalidInputException {
        ReserveSlotController reserve = new ReserveSlotController();
        String booking = reserve.reserve(anna, "s1").referenceId();
        reserve.reserve(mario, "s1");
        clock.advance(Duration.ofMinutes(1));
        reserve.reserve(luca, "s1");
        return booking;
    }

    private String offeredEntryOf(String userId) {
        return factory.getWaitlistDAO().findByUser(userId).stream()
                .filter(e -> e.getState() == WaitlistState.OFFERED).findFirst().orElseThrow().getId();
    }

    @Test
    void searchShowsOnlyTheSlotsOfTheChosenDay() throws Exception {
        SearchSlotsController search = new SearchSlotsController();
        assertEquals(1, search.listResources().size());

        SearchBean form = new SearchBean();
        form.setResourceId("r1");
        form.setDate(TestFixtures.NOW.toLocalDate().plusDays(2));
        List<SlotBean> found = search.searchSlots(form);
        assertEquals(1, found.size());
        assertEquals("s2", found.get(0).id());
        assertEquals("Sala A", search.getSlot("s1").resourceName());

        SearchBean unknown = new SearchBean();
        unknown.setResourceId("nope");
        unknown.setDate(TestFixtures.NOW.toLocalDate());
        assertThrows(NotFoundException.class, () -> search.searchSlots(unknown));
    }

    @Test
    void bookingsAreListedUntilTheirSlotEndsAndCannotBeCancelledTwice() throws Exception {
        CancelBookingController cancel = new CancelBookingController();
        String booking = new ReserveSlotController().reserve(anna, "s1").referenceId();
        List<BookingBean> active = cancel.listActiveBookings(anna);
        assertEquals(1, active.size());
        assertEquals("Sala A", active.get(0).resourceName());

        assertThrows(NotFoundException.class, () -> cancel.cancel(mario, booking));
        cancel.cancel(anna, booking);
        assertThrows(InvalidInputException.class, () -> cancel.cancel(anna, booking));

        String second = new ReserveSlotController().reserve(anna, "s2").referenceId();
        clock.advance(Duration.ofHours(49));
        assertThrows(InvalidInputException.class, () -> cancel.cancel(anna, second));
        clock.advance(Duration.ofHours(2));
        assertTrue(cancel.listActiveBookings(anna).isEmpty());
    }

    @Test
    void declinedOfferGoesToTheNextUserInTheQueue() throws Exception {
        new CancelBookingController().cancel(anna, annaBooksAndOthersQueue());
        WaitlistController waitlist = new WaitlistController();

        List<WaitlistEntryBean> marioEntries = waitlist.listActiveEntries(mario);
        assertEquals(1, marioEntries.size());
        assertTrue(marioEntries.get(0).isOffered());

        String marioEntry = offeredEntryOf("mario");
        waitlist.declineOffer(mario, marioEntry);
        assertThrows(InvalidInputException.class, () -> waitlist.declineOffer(mario, marioEntry));
        assertThrows(NotFoundException.class, () -> waitlist.declineOffer(anna, offeredEntryOf("luca")));
        assertEquals(WaitlistState.OFFERED, factory.getWaitlistDAO().findByUser("luca").get(0).getState());
    }

    @Test
    void leavingTheQueueWhileHoldingAnOfferPassesThePlaceOn() throws Exception {
        new CancelBookingController().cancel(anna, annaBooksAndOthersQueue());
        WaitlistController waitlist = new WaitlistController();

        String marioEntry = offeredEntryOf("mario");
        waitlist.leaveWaitlist(mario, marioEntry);
        assertThrows(InvalidInputException.class, () -> waitlist.leaveWaitlist(mario, marioEntry));
        assertThrows(InvalidInputException.class, () -> waitlist.confirmOffer(mario, marioEntry));
        assertFalse(waitlist.listActiveEntries(luca).isEmpty());
        assertEquals(WaitlistState.OFFERED, factory.getWaitlistDAO().findByUser("luca").get(0).getState());
    }

    @Test
    void expiredOffersAreProcessedWhenTheUserOpensTheApp() throws Exception {
        new CancelBookingController().cancel(anna, annaBooksAndOthersQueue());
        clock.advance(Duration.ofMinutes(WINDOW_MINUTES + 1L));

        NotificationsController notifications = new NotificationsController();
        assertFalse(notifications.list(mario).isEmpty());
        assertEquals(WaitlistState.EXPIRED, factory.getWaitlistDAO().findByUser("mario").get(0).getState());
        assertEquals(WaitlistState.OFFERED, factory.getWaitlistDAO().findByUser("luca").get(0).getState());

        assertTrue(notifications.countUnread(mario) > 0);
        notifications.markAllRead(mario);
        assertEquals(0, notifications.countUnread(mario));
    }
}
