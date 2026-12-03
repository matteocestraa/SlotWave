package it.uniroma2.ispw.slotwave.dao.memory;

import it.uniroma2.ispw.slotwave.dao.BookingDAO;
import it.uniroma2.ispw.slotwave.model.Booking;

import java.util.List;
import java.util.Optional;

public class InMemoryBookingDAO implements BookingDAO {
    private final InMemoryStore<Booking> store;

    public InMemoryBookingDAO(InMemoryStore<Booking> store) {
        this.store = store;
    }

    @Override
    public Optional<Booking> findById(String id) {
        return store.findById(id);
    }

    @Override
    public List<Booking> findBySlot(String slotId) {
        return store.findWhere(b -> b.getSlotId().equals(slotId), Booking::getCreatedAt);
    }

    @Override
    public List<Booking> findByUser(String userId) {
        return store.findWhere(b -> b.getUserId().equals(userId), Booking::getCreatedAt);
    }

    @Override
    public void save(Booking booking) {
        store.save(booking);
    }
}
