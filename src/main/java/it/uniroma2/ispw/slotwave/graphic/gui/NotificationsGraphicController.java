package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.controller.application.NotificationsController;
import it.uniroma2.ispw.slotwave.util.Formats;

public class NotificationsGraphicController {
    public NotificationsGraphicController(NotificationsView view, GuiNavigator navigator) {
        NotificationsController controller = new NotificationsController();
        view.getNotifications().getItems().setAll(controller.list(navigator.getSession()).stream()
                .map(n -> (n.read() ? "" : "NUOVA  ") + Formats.dateTime(n.createdAt()) + "    " + n.message())
                .toList());
        controller.markAllRead(navigator.getSession());
        view.getWaitlistButton().setOnAction(e -> navigator.showWaitlist());
    }
}
