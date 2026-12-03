package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class SlotDetailView {
    private final Label badge = new Label();
    private final Label resource = Ui.title("");
    private final Label when = Ui.subtitle("");
    private final Label places = Ui.muted("");
    private final Label hint = Ui.muted("");
    private final Button actionButton = new Button();
    private final Button backButton = new Button("Torna agli slot");
    private final VBox root;

    public SlotDetailView() {
        actionButton.getStyleClass().add("primary");
        VBox card = Ui.card();
        card.getChildren().addAll(badge, resource, when, places, hint, new HBox(Ui.GAP, actionButton, backButton));
        root = new VBox(card);
    }

    public void show(String resourceName, String window, String placesText, boolean full) {
        badge.setText(full ? "PIENO" : "LIBERO");
        badge.getStyleClass().setAll("badge", full ? "badge-full" : "badge-free");
        resource.setText(resourceName);
        when.setText(window);
        places.setText(placesText);
        hint.setText(full
                ? "Lo slot e' pieno: entrando in lista d'attesa riceverai una notifica appena un posto si libera, con una finestra di tempo per confermare."
                : "Confermando, il posto e' riservato a tuo nome.");
        actionButton.setText(full ? "Entra in lista d'attesa" : "Conferma prenotazione");
    }

    public Parent getRoot() {
        return root;
    }

    public Button getActionButton() {
        return actionButton;
    }

    public Button getBackButton() {
        return backButton;
    }
}
