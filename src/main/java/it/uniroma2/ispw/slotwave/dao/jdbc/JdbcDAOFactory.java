package it.uniroma2.ispw.slotwave.dao.jdbc;

import it.uniroma2.ispw.slotwave.dao.BookingDAO;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.dao.NotificationDAO;
import it.uniroma2.ispw.slotwave.dao.ResourceDAO;
import it.uniroma2.ispw.slotwave.dao.SlotDAO;
import it.uniroma2.ispw.slotwave.dao.TenantDAO;
import it.uniroma2.ispw.slotwave.dao.UnassignedSlotLogDAO;
import it.uniroma2.ispw.slotwave.dao.UserDAO;
import it.uniroma2.ispw.slotwave.dao.WaitlistDAO;

public class JdbcDAOFactory implements DAOFactory {
    private final UserDAO userDAO;
    private final TenantDAO tenantDAO;
    private final ResourceDAO resourceDAO;
    private final SlotDAO slotDAO;
    private final BookingDAO bookingDAO;
    private final WaitlistDAO waitlistDAO;
    private final NotificationDAO notificationDAO;
    private final UnassignedSlotLogDAO logDAO;

    public JdbcDAOFactory(JdbcConnectionProvider provider) {
        provider.createSchema();
        userDAO = new JdbcUserDAO(provider);
        tenantDAO = new JdbcTenantDAO(provider);
        resourceDAO = new JdbcResourceDAO(provider);
        slotDAO = new JdbcSlotDAO(provider);
        bookingDAO = new JdbcBookingDAO(provider);
        waitlistDAO = new JdbcWaitlistDAO(provider);
        notificationDAO = new JdbcNotificationDAO(provider);
        logDAO = new JdbcUnassignedSlotLogDAO(provider);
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
