package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class WaitlistView {
    private final ListView<String> entries = new ListView<>();
    private final Button confirmButton = new Button("Conferma offerta");
    private final Button declineButton = new Button("Rifiuta offerta");
    private final Button leaveButton = new Button("Esci dalla lista");
    private final VBox root;

    public WaitlistView() {
        confirmButton.getStyleClass().add("primary");
        leaveButton.getStyleClass().add("danger");
        VBox card = Ui.card();
        VBox.setVgrow(entries, Priority.ALWAYS);
        card.getChildren().addAll(Ui.subtitle("Sei in lista d'attesa per"), entries,
                Ui.muted("Quando ti viene offerto un posto hai una finestra di tempo per confermare; poi l'offerta passa al prossimo utente."),
                new HBox(Ui.GAP, confirmButton, declineButton, leaveButton));
        VBox.setVgrow(card, Priority.ALWAYS);
        root = new VBox(card);
    }

    public Parent getRoot() {
        return root;
    }

    public ListView<String> getEntries() {
        return entries;
    }

    public Button getConfirmButton() {
        return confirmButton;
    }

    public Button getDeclineButton() {
        return declineButton;
    }

    public Button getLeaveButton() {
        return leaveButton;
    }
}
