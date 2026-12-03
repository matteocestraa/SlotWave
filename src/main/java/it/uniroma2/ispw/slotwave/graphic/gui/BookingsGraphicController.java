package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.bean.BookingBean;
import it.uniroma2.ispw.slotwave.controller.application.CancelBookingController;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.util.Formats;

import java.util.ArrayList;
import java.util.List;

public class BookingsGraphicController {
    private final BookingsView view;
    private final GuiNavigator navigator;
    private final CancelBookingController controller = new CancelBookingController();
    private final List<BookingBean> shown = new ArrayList<>();

    public BookingsGraphicController(BookingsView view, GuiNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        view.getCancelButton().setOnAction(e -> cancelSelected());
        reload();
    }

    private void reload() {
        shown.clear();
        shown.addAll(controller.listActiveBookings(navigator.getSession()));
        view.getBookings().getItems().setAll(shown.stream()
                .map(b -> b.resourceName() + "    " + Formats.window(b.start(), b.end()))
                .toList());
    }

    private void cancelSelected() {
        int i = view.getBookings().getSelectionModel().getSelectedIndex();
        if (i < 0) {
            Ui.info("Seleziona una prenotazione");
            return;
        }
        if (!Ui.confirm("Vuoi annullare la prenotazione? Il posto verra' riassegnato alla lista d'attesa.")) {
            return;
        }
        try {
            controller.cancel(navigator.getSession(), shown.get(i).id());
            reload();
        } catch (InvalidInputException | NotFoundException e) {
            Ui.error(e.getMessage());
        }
    }
}
