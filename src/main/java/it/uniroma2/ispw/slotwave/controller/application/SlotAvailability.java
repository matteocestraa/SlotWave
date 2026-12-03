package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.dao.BookingDAO;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.dao.WaitlistDAO;
import it.uniroma2.ispw.slotwave.model.Booking;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.WaitlistEntry;
import it.uniroma2.ispw.slotwave.model.WaitlistState;

final class SlotAvailability {
    private final BookingDAO bookingDAO;
    private final WaitlistDAO waitlistDAO;

    SlotAvailability(DAOFactory factory) {
        this.bookingDAO = factory.getBookingDAO();
        this.waitlistDAO = factory.getWaitlistDAO();
    }

    int residual(Slot slot) {
        long confirmed = bookingDAO.findBySlot(slot.getId()).stream().filter(Booking::isConfirmed).count();
        long heldByOffers = waitlistDAO.findByState(WaitlistState.OFFERED).stream()
                .filter(e -> slot.getId().equals(e.getOfferedSlotId()))
                .count();
        return slot.residualCapacity(confirmed + heldByOffers);
    }

    int waiting(Slot slot) {
        return (int) waitlistDAO.findBySlot(slot.getId()).stream()
                .map(WaitlistEntry::getState)
                .filter(s -> s == WaitlistState.WAITLISTED)
                .count();
    }

    boolean hasConfirmedBooking(String userId, String slotId) {
        return bookingDAO.findBySlot(slotId).stream().anyMatch(b -> b.isConfirmed() && b.getUserId().equals(userId));
    }
}
