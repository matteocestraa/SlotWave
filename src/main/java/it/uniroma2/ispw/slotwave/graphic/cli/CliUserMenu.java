package it.uniroma2.ispw.slotwave.graphic.cli;

import it.uniroma2.ispw.slotwave.bean.BookingBean;
import it.uniroma2.ispw.slotwave.bean.ReservationOutcomeBean;
import it.uniroma2.ispw.slotwave.bean.ResourceBean;
import it.uniroma2.ispw.slotwave.bean.SearchBean;
import it.uniroma2.ispw.slotwave.bean.SlotBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.bean.WaitlistEntryBean;
import it.uniroma2.ispw.slotwave.controller.application.CancelBookingController;
import it.uniroma2.ispw.slotwave.controller.application.NotificationsController;
import it.uniroma2.ispw.slotwave.controller.application.ReserveSlotController;
import it.uniroma2.ispw.slotwave.controller.application.SearchSlotsController;
import it.uniroma2.ispw.slotwave.controller.application.WaitlistController;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.exception.OfferExpiredException;
import it.uniroma2.ispw.slotwave.util.Formats;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class CliUserMenu {
    private static final List<String> MENU = List.of("Cerca e prenota uno slot", "Le mie prenotazioni", "La mia lista d'attesa", "Notifiche");

    private final CliIO io;
    private final UserBean user;

    public CliUserMenu(CliIO io, UserBean user) {
        this.io = io;
        this.user = user;
    }

    public void show() {
        while (true) {
            long unread = new NotificationsController().countUnread(user);
            io.title("Menu - " + user.fullName() + (unread > 0 ? " (notifiche nuove: " + unread + ")" : ""));
            int choice = io.choose("Scelta (0 = esci):", MENU, s -> s);
            switch (choice) {
                case 0 -> searchAndReserve();
                case 1 -> myBookings();
                case 2 -> myWaitlist();
                case 3 -> notifications();
                default -> {
                    return;
                }
            }
        }
    }

    private void searchAndReserve() {
        SearchSlotsController search = new SearchSlotsController();
        List<ResourceBean> resources = search.listResources();
        int r = io.choose("Risorsa:", resources, b -> b.name() + " - " + b.type() + " (" + b.tenantName() + ")");
        if (r < 0) {
            return;
        }
        Optional<LocalDate> date = io.askDate("Giorno");
        if (date.isEmpty()) {
            return;
        }
        try {
            SearchBean criteria = new SearchBean();
            criteria.setResourceId(resources.get(r).id());
            criteria.setDate(date.get());
            List<SlotBean> slots = search.searchSlots(criteria);
            int s = io.choose("Slot:", slots, CliUserMenu::describe);
            if (s >= 0) {
                ReservationOutcomeBean outcome = new ReserveSlotController().reserve(user, slots.get(s).id());
                io.println((outcome.isBooked() ? "OK: " : "LISTA D'ATTESA: ") + outcome.message());
            }
        } catch (InvalidInputException | NotFoundException e) {
            io.error(e.getMessage());
        }
    }

    private void myBookings() {
        CancelBookingController controller = new CancelBookingController();
        List<BookingBean> bookings = controller.listActiveBookings(user);
        int b = io.choose("Prenotazione da annullare:", bookings,
                x -> x.resourceName() + ", " + Formats.window(x.start(), x.end()));
        if (b < 0 || !io.confirm("Annullare la prenotazione? Il posto sara' offerto alla lista d'attesa")) {
            return;
        }
        try {
            controller.cancel(user, bookings.get(b).id());
            io.println("Prenotazione annullata.");
        } catch (InvalidInputException | NotFoundException e) {
            io.error(e.getMessage());
        }
    }

    private void myWaitlist() {
        WaitlistController controller = new WaitlistController();
        List<WaitlistEntryBean> entries = controller.listActiveEntries(user);
        int e = io.choose("Voce:", entries, CliUserMenu::describe);
        if (e < 0) {
            return;
        }
        WaitlistEntryBean entry = entries.get(e);
        List<String> actions = entry.isOffered() ? List.of("Conferma l'offerta", "Rifiuta l'offerta") : List.of("Esci dalla lista d'attesa");
        int a = io.choose("Azione:", actions, s -> s);
        try {
            if (entry.isOffered() && a == 0) {
                controller.confirmOffer(user, entry.id());
                io.println("Offerta confermata: la prenotazione e' in 'Le mie prenotazioni'.");
            } else if (entry.isOffered() && a == 1) {
                controller.declineOffer(user, entry.id());
                io.println("Offerta rifiutata.");
            } else if (a == 0) {
                controller.leaveWaitlist(user, entry.id());
                io.println("Sei uscito dalla lista d'attesa.");
            }
        } catch (OfferExpiredException | InvalidInputException | NotFoundException ex) {
            io.error(ex.getMessage());
        }
    }

    private void notifications() {
        NotificationsController controller = new NotificationsController();
        controller.list(user).forEach(n -> io.println((n.read() ? "  " : "* ") + Formats.dateTime(n.createdAt()) + "  " + n.message()));
        controller.markAllRead(user);
    }

    private static String describe(SlotBean s) {
        String state = s.isFull() ? "PIENO, " + s.waitlistSize() + " in attesa" : s.residual() + "/" + s.capacity() + " liberi";
        return Formats.window(s.start(), s.end()) + "  [" + state + "]";
    }

    private static String describe(WaitlistEntryBean e) {
        String base = e.resourceName() + ", " + Formats.dateTime(e.waitedStart());
        if (e.isOffered()) {
            return base + " - POSTO OFFERTO per " + Formats.dateTime(e.offeredStart()) + ", conferma entro " + Formats.dateTime(e.offerExpiresAt());
        }
        return base + " - in attesa";
    }
}
