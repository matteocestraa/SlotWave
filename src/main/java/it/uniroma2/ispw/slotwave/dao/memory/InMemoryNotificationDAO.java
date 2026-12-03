package it.uniroma2.ispw.slotwave.dao.memory;

import it.uniroma2.ispw.slotwave.dao.NotificationDAO;
import it.uniroma2.ispw.slotwave.model.Notification;

import java.util.Comparator;
import java.util.List;

public class InMemoryNotificationDAO implements NotificationDAO {
    private final InMemoryStore<Notification> store;

    public InMemoryNotificationDAO(InMemoryStore<Notification> store) {
        this.store = store;
    }

    @Override
    public List<Notification> findByUser(String userId) {
        return store.findWhere(n -> n.getUserId().equals(userId)).stream()
                .sorted(Comparator.comparing(Notification::getCreatedAt).reversed())
                .toList();
    }

    @Override
    public void save(Notification notification) {
        store.save(notification);
    }
}
