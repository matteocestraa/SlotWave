package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.bean.WaitlistEntryBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NoEligibleCandidateException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.exception.OfferExpiredException;
import it.uniroma2.ispw.slotwave.model.Booking;
import it.uniroma2.ispw.slotwave.model.BookingState;
import it.uniroma2.ispw.slotwave.model.Resource;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.UnassignedSlotLog;
import it.uniroma2.ispw.slotwave.model.User;
import it.uniroma2.ispw.slotwave.model.WaitlistEntry;
import it.uniroma2.ispw.slotwave.model.WaitlistState;
import it.uniroma2.ispw.slotwave.notification.NotificationService;
import it.uniroma2.ispw.slotwave.policy.AssignmentPolicy;
import it.uniroma2.ispw.slotwave.policy.AssignmentPolicyFactory;
import it.uniroma2.ispw.slotwave.policy.WaitlistCandidate;
import it.uniroma2.ispw.slotwave.util.Formats;
import it.uniroma2.ispw.slotwave.util.Ids;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class WaitlistController {
    private static final Logger LOGGER = Logger.getLogger(WaitlistController.class.getName());
    private static final String ENTRY_NOT_FOUND = "Voce di lista d'attesa non trovata";

    private final DAOFactory factory = AppContext.get().getDaoFactory();
    private final Clock clock = AppContext.get().getClock();
    private final NotificationService notifications = AppContext.get().getNotificationCenter();
    private final BeanMapper mapper = new BeanMapper(factory);
    private final SlotAvailability availability = new SlotAvailability(factory);

    public Optional<WaitlistEntry> reassignFreedPlace(String slotId) throws NotFoundException {
        Slot slot = mapper.slot(slotId);
        Resource resource = mapper.resource(slot.getResourceId());
        LocalDateTime now = LocalDateTime.now(clock);
        if (availability.residual(slot) == 0) {
            return Optional.empty();
        }
        AssignmentPolicy policy = AssignmentPolicyFactory.create(resource.getPolicyType());
        try {
            if (slot.hasStarted(now)) {
                throw new NoEligibleCandidateException(slotId, "Lo slot e' gia' iniziato");
            }
            WaitlistCandidate chosen = policy.selectNext(slot, candidatesFor(slot));
            WaitlistEntry entry = chosen.entry();
            entry.offer(slot.getId(), now.plusMinutes(resource.getConfirmationWindowMinutes()));
            factory.getWaitlistDAO().save(entry);
            notifications.notifyUser(entry.getUserId(), "Si e' liberato un posto: " + describe(slot)
                    + ". Conferma entro " + Formats.dateTime(entry.getOfferExpiresAt()) + " o l'offerta scade.");
            return Optional.of(entry);
        } catch (NoEligibleCandidateException e) {
            logUnassigned(resource, e);
            return Optional.empty();
        }
    }

    public void confirmOffer(UserBean user, String entryId) throws NotFoundException, OfferExpiredException, InvalidInputException {
        WaitlistEntry entry = ownEntry(user, entryId);
        if (entry.getState() != WaitlistState.OFFERED) {
            throw new InvalidInputException("Non c'e' nessuna offerta in sospeso per questa voce");
        }
        if (entry.isOfferExpired(LocalDateTime.now(clock))) {
            expireAndReassign(entry);
            throw new OfferExpiredException("La finestra di conferma e' scaduta: il posto e' stato offerto al prossimo utente");
        }
        entry.confirm();
        factory.getWaitlistDAO().save(entry);
        Slot slot = mapper.slot(entry.getOfferedSlotId());
        factory.getBookingDAO().save(new Booking(Ids.newId(), user.id(), slot.getId(), LocalDateTime.now(clock), BookingState.CONFIRMED));
        notifications.notifyUser(user.id(), "Prenotazione confermata dalla lista d'attesa: " + describe(slot));
    }

    public void declineOffer(UserBean user, String entryId) throws NotFoundException, InvalidInputException {
        WaitlistEntry entry = ownEntry(user, entryId);
        if (entry.getState() != WaitlistState.OFFERED) {
            throw new InvalidInputException("Non c'e' nessuna offerta in sospeso per questa voce");
        }
        expireAndReassign(entry);
    }

    public void leaveWaitlist(UserBean user, String entryId) throws NotFoundException, InvalidInputException {
        WaitlistEntry entry = ownEntry(user, entryId);
        if (!entry.getState().isActive()) {
            throw new InvalidInputException("Non sei piu' in questa lista d'attesa");
        }
        String heldSlot = entry.getState() == WaitlistState.OFFERED ? entry.getOfferedSlotId() : null;
        entry.leave();
        factory.getWaitlistDAO().save(entry);
        if (heldSlot != null) {
            reassignFreedPlace(heldSlot);
        }
    }

    public void processExpiredOffers() {
        LocalDateTime now = LocalDateTime.now(clock);
        for (WaitlistEntry entry : factory.getWaitlistDAO().findByState(WaitlistState.OFFERED)) {
            if (entry.isOfferExpired(now)) {
                try {
                    expireAndReassign(entry);
                } catch (NotFoundException e) {
                    LOGGER.warning(() -> "Expired offer on a missing slot: " + e.getMessage());
                }
            }
        }
    }

    public List<WaitlistEntryBean> listActiveEntries(UserBean user) {
        processExpiredOffers();
        return factory.getWaitlistDAO().findByUser(user.id()).stream()
                .filter(e -> e.getState().isActive())
                .map(this::toBean)
                .flatMap(Optional::stream)
                .toList();
    }

    private void expireAndReassign(WaitlistEntry entry) throws NotFoundException {
        String freedSlotId = entry.getOfferedSlotId();
        entry.expire();
        factory.getWaitlistDAO().save(entry);
        notifications.notifyUser(entry.getUserId(), "La tua offerta dalla lista d'attesa e' scaduta.");
        reassignFreedPlace(freedSlotId);
    }

    private List<WaitlistCandidate> candidatesFor(Slot freed) {
        LocalDateTime now = LocalDateTime.now(clock);
        return factory.getSlotDAO().findByResource(freed.getResourceId()).stream()
                .filter(s -> !s.hasStarted(now))
                .flatMap(s -> factory.getWaitlistDAO().findBySlot(s.getId()).stream()
                        .filter(e -> e.getState() == WaitlistState.WAITLISTED)
                        .filter(e -> !availability.hasConfirmedBooking(e.getUserId(), freed.getId()))
                        .map(e -> new WaitlistCandidate(e, s, priorityOf(e.getUserId()))))
                .toList();
    }

    private int priorityOf(String userId) {
        return factory.getUserDAO().findById(userId).map(User::getPriorityScore).orElse(0);
    }

    private void logUnassigned(Resource resource, NoEligibleCandidateException e) {
        LOGGER.fine(() -> "Place left unassigned on slot " + e.getSlotId() + ": " + e.getMessage());
        factory.getUnassignedSlotLogDAO().save(new UnassignedSlotLog(Ids.newId(), resource.getTenantId(), e.getSlotId(),
                LocalDateTime.now(clock), e.getMessage()));
    }

    private WaitlistEntry ownEntry(UserBean user, String entryId) throws NotFoundException {
        return factory.getWaitlistDAO().findById(entryId)
                .filter(e -> e.getUserId().equals(user.id()))
                .orElseThrow(() -> new NotFoundException(ENTRY_NOT_FOUND));
    }

    private Optional<WaitlistEntryBean> toBean(WaitlistEntry e) {
        Optional<Slot> waited = factory.getSlotDAO().findById(e.getSlotId());
        Optional<Slot> offered = Optional.ofNullable(e.getOfferedSlotId()).flatMap(factory.getSlotDAO()::findById);
        return waited.map(s -> new WaitlistEntryBean(e.getId(), mapper.resourceName(s.getResourceId()), s.getStart(),
                e.getState().name(), offered.map(Slot::getStart).orElse(null), e.getOfferExpiresAt()));
    }

    private String describe(Slot slot) {
        return mapper.resourceName(slot.getResourceId()) + ", " + Formats.window(slot.getStart(), slot.getEnd());
    }
}
