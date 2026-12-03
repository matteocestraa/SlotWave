package it.uniroma2.ispw.slotwave.dao.file;

import it.uniroma2.ispw.slotwave.dao.BookingDAO;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.dao.NotificationDAO;
import it.uniroma2.ispw.slotwave.dao.ResourceDAO;
import it.uniroma2.ispw.slotwave.dao.SlotDAO;
import it.uniroma2.ispw.slotwave.dao.TenantDAO;
import it.uniroma2.ispw.slotwave.dao.UnassignedSlotLogDAO;
import it.uniroma2.ispw.slotwave.dao.UserDAO;
import it.uniroma2.ispw.slotwave.dao.WaitlistDAO;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryNotificationDAO;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryResourceDAO;
import it.uniroma2.ispw.slotwave.dao.memory.InMemorySlotDAO;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryTenantDAO;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryUnassignedSlotLogDAO;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryUserDAO;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryWaitlistDAO;
import it.uniroma2.ispw.slotwave.model.Notification;
import it.uniroma2.ispw.slotwave.model.Resource;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.Tenant;
import it.uniroma2.ispw.slotwave.model.UnassignedSlotLog;
import it.uniroma2.ispw.slotwave.model.User;
import it.uniroma2.ispw.slotwave.model.WaitlistEntry;

import java.nio.file.Path;

public class FileDAOFactory implements DAOFactory {
    private final UserDAO userDAO;
    private final TenantDAO tenantDAO;
    private final ResourceDAO resourceDAO;
    private final SlotDAO slotDAO;
    private final BookingDAO bookingDAO;
    private final WaitlistDAO waitlistDAO;
    private final NotificationDAO notificationDAO;
    private final UnassignedSlotLogDAO logDAO;

    public FileDAOFactory(Path folder) {
        userDAO = new InMemoryUserDAO(new FileStore<>(folder, "users", User.class, User::getId));
        tenantDAO = new InMemoryTenantDAO(new FileStore<>(folder, "tenants", Tenant.class, Tenant::getId));
        resourceDAO = new InMemoryResourceDAO(new FileStore<>(folder, "resources", Resource.class, Resource::getId));
        slotDAO = new InMemorySlotDAO(new FileStore<>(folder, "slots", Slot.class, Slot::getId));
        bookingDAO = new FileBookingDAO(folder);
        waitlistDAO = new InMemoryWaitlistDAO(new FileStore<>(folder, "waitlist", WaitlistEntry.class, WaitlistEntry::getId));
        notificationDAO = new InMemoryNotificationDAO(new FileStore<>(folder, "notifications", Notification.class, Notification::getId));
        logDAO = new InMemoryUnassignedSlotLogDAO(new FileStore<>(folder, "unassigned", UnassignedSlotLog.class, UnassignedSlotLog::getId));
    }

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
