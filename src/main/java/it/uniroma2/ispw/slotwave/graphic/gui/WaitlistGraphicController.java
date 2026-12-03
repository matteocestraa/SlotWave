package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.bean.WaitlistEntryBean;
import it.uniroma2.ispw.slotwave.controller.application.WaitlistController;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.exception.OfferExpiredException;
import it.uniroma2.ispw.slotwave.util.Formats;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class WaitlistGraphicController {
    private final WaitlistView view;
    private final GuiNavigator navigator;
    private final WaitlistController controller = new WaitlistController();
    private final List<WaitlistEntryBean> shown = new ArrayList<>();

    public WaitlistGraphicController(WaitlistView view, GuiNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        view.getConfirmButton().setOnAction(e -> confirm());
        view.getDeclineButton().setOnAction(e -> decline());
        view.getLeaveButton().setOnAction(e -> leave());
        reload();
    }

    private void reload() {
        shown.clear();
        shown.addAll(controller.listActiveEntries(navigator.getSession()));
        view.getEntries().getItems().setAll(shown.stream().map(WaitlistGraphicController::describe).toList());
    }

    private void confirm() {
        Optional<WaitlistEntryBean> e = selected();
        if (e.isEmpty()) {
            return;
        }
        try {
            controller.confirmOffer(navigator.getSession(), e.get().id());
            Ui.info("Offerta confermata: trovi la prenotazione in 'Prenotazioni'.");
            navigator.showBookings();
        } catch (OfferExpiredException ex) {
            Ui.error(ex.getMessage());
            reload();
        } catch (InvalidInputException | NotFoundException ex) {
            Ui.error(ex.getMessage());
        }
    }

    private void decline() {
        Optional<WaitlistEntryBean> e = selected();
        if (e.isEmpty()) {
            return;
        }
        try {
            controller.declineOffer(navigator.getSession(), e.get().id());
            reload();
        } catch (InvalidInputException | NotFoundException ex) {
            Ui.error(ex.getMessage());
        }
    }

    private void leave() {
        Optional<WaitlistEntryBean> e = selected();
        if (e.isEmpty() || !Ui.confirm("Vuoi uscire dalla lista d'attesa?")) {
            return;
        }
        try {
            controller.leaveWaitlist(navigator.getSession(), e.get().id());
            reload();
        } catch (InvalidInputException | NotFoundException ex) {
            Ui.error(ex.getMessage());
        }
    }

    private Optional<WaitlistEntryBean> selected() {
        int i = view.getEntries().getSelectionModel().getSelectedIndex();
        if (i < 0) {
            Ui.info("Seleziona una voce della lista");
            return Optional.empty();
        }
        return Optional.of(shown.get(i));
    }

    private static String describe(WaitlistEntryBean e) {
        String base = e.resourceName() + "    " + Formats.dateTime(e.waitedStart());
        if (e.isOffered()) {
            return base + "    POSTO OFFERTO per " + Formats.dateTime(e.offeredStart()) + " - conferma entro " + Formats.dateTime(e.offerExpiresAt());
        }
        return base + "    in attesa";
    }
}
