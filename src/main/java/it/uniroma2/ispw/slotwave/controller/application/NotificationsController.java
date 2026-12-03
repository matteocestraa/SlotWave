package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.NotificationBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.dao.NotificationDAO;
import it.uniroma2.ispw.slotwave.model.Notification;

import java.util.List;

public class NotificationsController {
    private final NotificationDAO notificationDAO = AppContext.get().getDaoFactory().getNotificationDAO();

    public List<NotificationBean> list(UserBean user) {
        new WaitlistController().processExpiredOffers();
        return notificationDAO.findByUser(user.id()).stream()
                .map(n -> new NotificationBean(n.getMessage(), n.getCreatedAt(), n.isRead()))
                .toList();
    }

    public long countUnread(UserBean user) {
        return notificationDAO.findByUser(user.id()).stream().filter(n -> !n.isRead()).count();
    }

    public void markAllRead(UserBean user) {
        for (Notification n : notificationDAO.findByUser(user.id())) {
            if (!n.isRead()) {
                n.markRead();
                notificationDAO.save(n);
            }
        }
    }
}
