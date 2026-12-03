package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.ReservationOutcomeBean;
import it.uniroma2.ispw.slotwave.bean.ReservationOutcomeBean.Outcome;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.exception.SlotFullException;
import it.uniroma2.ispw.slotwave.model.Booking;
import it.uniroma2.ispw.slotwave.model.BookingState;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.WaitlistEntry;
import it.uniroma2.ispw.slotwave.util.Formats;
import it.uniroma2.ispw.slotwave.util.Ids;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.logging.Logger;

public class ReserveSlotController {
    private static final Logger LOGGER = Logger.getLogger(ReserveSlotController.class.getName());

    private final DAOFactory factory = AppContext.get().getDaoFactory();
    private final BeanMapper mapper = new BeanMapper(factory);
    private final SlotAvailability availability = new SlotAvailability(factory);

    public ReservationOutcomeBean reserve(UserBean user, String slotId) throws NotFoundException, InvalidInputException {
        new WaitlistController().processExpiredOffers();
        Slot slot = mapper.slot(slotId);
        LocalDateTime now = LocalDateTime.now(AppContext.get().getClock());
        if (slot.hasStarted(now)) {
            throw new InvalidInputException("Questo slot e' gia' iniziato");
        }
        if (availability.hasConfirmedBooking(user.id(), slotId)) {
            throw new InvalidInputException("Hai gia' una prenotazione per questo slot");
        }
        Optional<WaitlistEntry> waiting = activeEntry(user.id(), slotId);
        if (waiting.isPresent()) {
            return new ReservationOutcomeBean(Outcome.WAITLISTED, waiting.get().getId(), "Sei gia' in lista d'attesa per questo slot");
        }
        try {
            Booking booking = book(user.id(), slot, now);
            notifyUser(user.id(), "Prenotazione confermata: " + describe(slot));
            return new ReservationOutcomeBean(Outcome.BOOKED, booking.getId(), "Prenotazione confermata: " + describe(slot));
        } catch (SlotFullException e) {
            LOGGER.fine(() -> "Slot full, moving user to the waitlist: " + e.getSlotId());
            WaitlistEntry entry = joinWaitlist(user.id(), slot, now);
            return new ReservationOutcomeBean(Outcome.WAITLISTED, entry.getId(),
                    "Lo slot e' pieno: sei stato aggiunto alla lista d'attesa. Riceverai una notifica se si libera un posto.");
        }
    }

    private Booking book(String userId, Slot slot, LocalDateTime now) throws SlotFullException {
        if (availability.residual(slot) == 0) {
            throw new SlotFullException(slot.getId());
        }
        Booking booking = new Booking(Ids.newId(), userId, slot.getId(), now, BookingState.CONFIRMED);
        factory.getBookingDAO().save(booking);
        return booking;
    }

    private WaitlistEntry joinWaitlist(String userId, Slot slot, LocalDateTime now) {
        WaitlistEntry entry = new WaitlistEntry(Ids.newId(), userId, slot.getId(), now);
        factory.getWaitlistDAO().save(entry);
        notifyUser(userId, "Sei stato aggiunto alla lista d'attesa di " + describe(slot));
        return entry;
    }

    private Optional<WaitlistEntry> activeEntry(String userId, String slotId) {
        return factory.getWaitlistDAO().findByUser(userId).stream()
                .filter(e -> e.getSlotId().equals(slotId) && e.getState().isActive())
                .findFirst();
    }

    private String describe(Slot slot) {
        return mapper.resourceName(slot.getResourceId()) + ", " + Formats.window(slot.getStart(), slot.getEnd());
    }

    private static void notifyUser(String userId, String message) {
        AppContext.get().getNotificationCenter().notifyUser(userId, message);
    }
}
