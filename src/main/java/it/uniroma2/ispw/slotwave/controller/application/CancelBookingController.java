package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.BookingBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.model.Booking;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.util.Formats;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class CancelBookingController {
    private final DAOFactory factory = AppContext.get().getDaoFactory();
    private final BeanMapper mapper = new BeanMapper(factory);

    public List<BookingBean> listActiveBookings(UserBean user) {
        LocalDateTime now = LocalDateTime.now(AppContext.get().getClock());
        completeEndedBookings(user.id(), now);
        return factory.getBookingDAO().findByUser(user.id()).stream()
                .filter(Booking::isConfirmed)
                .map(b -> toBean(b, now))
                .flatMap(Optional::stream)
                .toList();
    }

    public void cancel(UserBean user, String bookingId) throws NotFoundException, InvalidInputException {
        Booking booking = factory.getBookingDAO().findById(bookingId)
                .filter(b -> b.getUserId().equals(user.id()))
                .orElseThrow(() -> new NotFoundException("Prenotazione non trovata"));
        if (!booking.isConfirmed()) {
            throw new InvalidInputException("Si possono annullare solo prenotazioni confermate");
        }
        Slot slot = mapper.slot(booking.getSlotId());
        if (slot.hasStarted(LocalDateTime.now(AppContext.get().getClock()))) {
            throw new InvalidInputException("Lo slot e' gia' iniziato e non puo' essere annullato");
        }
        booking.cancel();
        factory.getBookingDAO().save(booking);
        AppContext.get().getNotificationCenter().notifyUser(user.id(),
                "Prenotazione annullata: " + mapper.resourceName(slot.getResourceId()) + ", " + Formats.window(slot.getStart(), slot.getEnd()));
        new WaitlistController().reassignFreedPlace(slot.getId());
    }

    private void completeEndedBookings(String userId, LocalDateTime now) {
        for (Booking b : factory.getBookingDAO().findByUser(userId)) {
            boolean ended = b.isConfirmed() && factory.getSlotDAO().findById(b.getSlotId()).map(s -> !s.getEnd().isAfter(now)).orElse(false);
            if (ended) {
                b.complete();
                factory.getBookingDAO().save(b);
            }
        }
    }

    private Optional<BookingBean> toBean(Booking b, LocalDateTime now) {
        return factory.getSlotDAO().findById(b.getSlotId())
                .filter(s -> s.getEnd().isAfter(now))
                .map(s -> new BookingBean(b.getId(), s.getId(), mapper.resourceName(s.getResourceId()), s.getStart(), s.getEnd(),
                        b.getState().name()));
    }
}
