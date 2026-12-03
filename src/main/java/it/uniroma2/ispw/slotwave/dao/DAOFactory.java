package it.uniroma2.ispw.slotwave.dao;

public interface DAOFactory {
    UserDAO getUserDAO();

    TenantDAO getTenantDAO();

    ResourceDAO getResourceDAO();

    SlotDAO getSlotDAO();

    BookingDAO getBookingDAO();

    WaitlistDAO getWaitlistDAO();

    NotificationDAO getNotificationDAO();

    UnassignedSlotLogDAO getUnassignedSlotLogDAO();
}
