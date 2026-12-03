package it.uniroma2.ispw.slotwave.dao;

import it.uniroma2.ispw.slotwave.model.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingDAO {
    Optional<Booking> findById(String id);

    List<Booking> findBySlot(String slotId);

    List<Booking> findByUser(String userId);

    void save(Booking booking);
}
