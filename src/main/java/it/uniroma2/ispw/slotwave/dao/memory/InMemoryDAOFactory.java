package it.uniroma2.ispw.slotwave.dao.memory;

import it.uniroma2.ispw.slotwave.dao.BookingDAO;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.dao.NotificationDAO;
import it.uniroma2.ispw.slotwave.dao.ResourceDAO;
import it.uniroma2.ispw.slotwave.dao.SlotDAO;
import it.uniroma2.ispw.slotwave.dao.TenantDAO;
import it.uniroma2.ispw.slotwave.dao.UnassignedSlotLogDAO;
import it.uniroma2.ispw.slotwave.dao.UserDAO;
import it.uniroma2.ispw.slotwave.dao.WaitlistDAO;
import it.uniroma2.ispw.slotwave.model.Booking;
import it.uniroma2.ispw.slotwave.model.Notification;
import it.uniroma2.ispw.slotwave.model.Resource;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.Tenant;
import it.uniroma2.ispw.slotwave.model.UnassignedSlotLog;
import it.uniroma2.ispw.slotwave.model.User;
import it.uniroma2.ispw.slotwave.model.WaitlistEntry;

public class InMemoryDAOFactory implements DAOFactory {
    private final UserDAO userDAO = new InMemoryUserDAO(new InMemoryStore<>(User::getId));
    private final TenantDAO tenantDAO = new InMemoryTenantDAO(new InMemoryStore<>(Tenant::getId));
    private final ResourceDAO resourceDAO = new InMemoryResourceDAO(new InMemoryStore<>(Resource::getId));
    private final SlotDAO slotDAO = new InMemorySlotDAO(new InMemoryStore<>(Slot::getId));
    private final BookingDAO bookingDAO = new InMemoryBookingDAO(new InMemoryStore<>(Booking::getId));
    private final WaitlistDAO waitlistDAO = new InMemoryWaitlistDAO(new InMemoryStore<>(WaitlistEntry::getId));
    private final NotificationDAO notificationDAO = new InMemoryNotificationDAO(new InMemoryStore<>(Notification::getId));
    private final UnassignedSlotLogDAO logDAO = new InMemoryUnassignedSlotLogDAO(new InMemoryStore<>(UnassignedSlotLog::getId));

    @Override
    public UserDAO getUserDAO() {
        return userDAO;
    }

    @Override
    public TenantDAO getTenantDAO() {
        return tenantDAO;
    }

    @Override
    public ResourceDAO getResourceDAO() {
        return resourceDAO;
    }

    @Override
    public SlotDAO getSlotDAO() {
        return slotDAO;
    }

    @Override
    public BookingDAO getBookingDAO() {
        return bookingDAO;
    }

    @Override
    public WaitlistDAO getWaitlistDAO() {
        return waitlistDAO;
    }

    @Override
    public NotificationDAO getNotificationDAO() {
        return notificationDAO;
    }

    @Override
    public UnassignedSlotLogDAO getUnassignedSlotLogDAO() {
        return logDAO;
    }
}
