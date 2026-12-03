package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class NotificationsView {
    private final ListView<String> notifications = new ListView<>();
    private final Button waitlistButton = new Button("Vai alla lista d'attesa");
    private final VBox root;

    public NotificationsView() {
        waitlistButton.getStyleClass().add("primary");
        VBox card = Ui.card();
        VBox.setVgrow(notifications, Priority.ALWAYS);
        card.getChildren().addAll(Ui.subtitle("Notifiche"), notifications, new HBox(Ui.GAP, waitlistButton));
        VBox.setVgrow(card, Priority.ALWAYS);
        root = new VBox(card);
    }

    public Parent getRoot() {
        return root;
    }

    public ListView<String> getNotifications() {
        return notifications;
    }

    public Button getWaitlistButton() {
        return waitlistButton;
    }
}
