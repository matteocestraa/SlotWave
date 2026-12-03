package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.bean.ReservationOutcomeBean;
import it.uniroma2.ispw.slotwave.bean.SlotBean;
import it.uniroma2.ispw.slotwave.controller.application.ReserveSlotController;
import it.uniroma2.ispw.slotwave.controller.application.SearchSlotsController;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.util.Formats;

public class SlotDetailGraphicController {
    private final GuiNavigator navigator;
    private final SlotBean slot;

    public SlotDetailGraphicController(SlotDetailView view, GuiNavigator navigator, SlotBean selected) {
        this.navigator = navigator;
        this.slot = refreshed(selected);
        String placesText = slot.isFull()
                ? "Posti: 0/" + slot.capacity() + " - persone in lista d'attesa: " + slot.waitlistSize()
                : "Posti liberi: " + slot.residual() + "/" + slot.capacity();
        view.show(slot.resourceName(), Formats.window(slot.start(), slot.end()), placesText, slot.isFull());
        view.getActionButton().setOnAction(e -> reserve());
        view.getBackButton().setOnAction(e -> navigator.showHome());
    }

    private void reserve() {
        try {
            ReservationOutcomeBean outcome = new ReserveSlotController().reserve(navigator.getSession(), slot.id());
            Ui.info(outcome.message());
            if (outcome.isBooked()) {
                navigator.showBookings();
            } else {
                navigator.showWaitlist();
            }
        } catch (InvalidInputException | NotFoundException e) {
            Ui.error(e.getMessage());
        }
    }

    private static SlotBean refreshed(SlotBean s) {
        try {
            return new SearchSlotsController().getSlot(s.id());
        } catch (NotFoundException e) {
            return s;
        }
    }
}
