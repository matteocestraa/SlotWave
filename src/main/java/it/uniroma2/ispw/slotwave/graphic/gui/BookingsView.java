package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class BookingsView {
    private final ListView<String> bookings = new ListView<>();
    private final Button cancelButton = new Button("Annulla prenotazione");
    private final VBox root;

    public BookingsView() {
        cancelButton.getStyleClass().add("danger");
        VBox card = Ui.card();
        VBox.setVgrow(bookings, Priority.ALWAYS);
        card.getChildren().addAll(Ui.subtitle("Prenotazioni attive"), bookings,
                Ui.muted("Annullando, il posto viene offerto automaticamente al prossimo utente in lista d'attesa."), cancelButton);
        VBox.setVgrow(card, Priority.ALWAYS);
        root = new VBox(card);
    }

    public Parent getRoot() {
        return root;
    }

    public ListView<String> getBookings() {
        return bookings;
    }

    public Button getCancelButton() {
        return cancelButton;
    }
}
