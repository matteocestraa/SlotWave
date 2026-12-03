package it.uniroma2.ispw.slotwave.dao;

import it.uniroma2.ispw.slotwave.model.Notification;

import java.util.List;

public interface NotificationDAO {
    List<Notification> findByUser(String userId);

    void save(Notification notification);
}
