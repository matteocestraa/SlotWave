package it.uniroma2.ispw.slotwave.notification;

import it.uniroma2.ispw.slotwave.model.Notification;

public interface NotificationObserver {
    void update(Notification notification);
}
