package it.uniroma2.ispw.slotwave.controller;

import it.uniroma2.ispw.slotwave.TestFixtures;
import it.uniroma2.ispw.slotwave.TestFixtures.MovableClock;
import it.uniroma2.ispw.slotwave.bean.ReservationOutcomeBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.controller.application.ReserveSlotController;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.WaitlistState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsible: Matteo Cestra
class ReserveSlotControllerTest {
    private DAOFactory factory;
    private UserBean anna;
    private UserBean mario;

    @BeforeEach
    void setUp() {
        factory = TestFixtures.initContext(new MovableClock());
        TestFixtures.resource(factory, PolicyType.FIFO, 30);
        TestFixtures.slot(factory, "s1", 24, 1);
        TestFixtures.user(factory, "anna", 0);
        TestFixtures.user(factory, "mario", 0);
        anna = new UserBean("anna", "anna@test.it", "Anna", false, null);
        mario = new UserBean("mario", "mario@test.it", "Mario", false, null);
    }

    @Test
    void reservesWhenResidualCapacityIsPositive() throws NotFoundException, InvalidInputException {
        ReservationOutcomeBean outcome = new ReserveSlotController().reserve(anna, "s1");
        assertTrue(outcome.isBooked());
        assertEquals(1, factory.getBookingDAO().findBySlot("s1").size());
    }

    @Test
    void fullSlotMovesTheUserToTheWaitlist() throws NotFoundException, InvalidInputException {
        ReserveSlotController controller = new ReserveSlotController();
        controller.reserve(anna, "s1");
        ReservationOutcomeBean outcome = controller.reserve(mario, "s1");
        assertFalse(outcome.isBooked());
        assertEquals(1, factory.getBookingDAO().findBySlot("s1").size());
        assertEquals(WaitlistState.WAITLISTED, factory.getWaitlistDAO().findById(outcome.referenceId()).orElseThrow().getState());
    }

    @Test
    void secondBookingOfTheSameUserIsRejected() throws NotFoundException, InvalidInputException {
        ReserveSlotController controller = new ReserveSlotController();
        controller.reserve(anna, "s1");
        assertThrows(InvalidInputException.class, () -> controller.reserve(anna, "s1"));
    }
}
