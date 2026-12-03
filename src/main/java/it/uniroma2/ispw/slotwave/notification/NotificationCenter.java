package it.uniroma2.ispw.slotwave.notification;

import it.uniroma2.ispw.slotwave.dao.NotificationDAO;
import it.uniroma2.ispw.slotwave.model.Notification;
import it.uniroma2.ispw.slotwave.util.Ids;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class NotificationCenter implements NotificationService {
    private final List<NotificationObserver> observers = new CopyOnWriteArrayList<>();
    private final NotificationDAO notificationDAO;
    private final Clock clock;

    public NotificationCenter(NotificationDAO notificationDAO, Clock clock) {
        this.notificationDAO = notificationDAO;
        this.clock = clock;
    }

    public void attach(NotificationObserver observer) {
        observers.add(observer);
    }

    public void detach(NotificationObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyUser(String userId, String message) {
        Notification n = new Notification(Ids.newId(), userId, message, LocalDateTime.now(clock), false);
        notificationDAO.save(n);
        observers.forEach(o -> o.update(n));
    }
}
