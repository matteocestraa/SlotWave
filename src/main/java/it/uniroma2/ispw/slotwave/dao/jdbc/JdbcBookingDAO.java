package it.uniroma2.ispw.slotwave.dao.jdbc;

import it.uniroma2.ispw.slotwave.dao.BookingDAO;
import it.uniroma2.ispw.slotwave.model.Booking;
import it.uniroma2.ispw.slotwave.model.BookingState;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JdbcBookingDAO extends AbstractJdbcDAO<Booking> implements BookingDAO {
    private static final String COLUMNS = "SELECT id, user_id, slot_id, created_at, state FROM bookings";

    public JdbcBookingDAO(JdbcConnectionProvider provider) {
        super(provider);
    }

    @Override
    protected RowMapper<Booking> mapper() {
        return rs -> new Booking(rs.getString("id"), rs.getString("user_id"), rs.getString("slot_id"),
                rs.getObject("created_at", LocalDateTime.class), BookingState.valueOf(rs.getString("state")));
    }

    @Override
    public Optional<Booking> findById(String id) {
        return queryOne(COLUMNS + " WHERE id = ?", id);
    }

    @Override
    public List<Booking> findBySlot(String slotId) {
        return query(COLUMNS + " WHERE slot_id = ? ORDER BY created_at", slotId);
    }

    @Override
    public List<Booking> findByUser(String userId) {
        return query(COLUMNS + " WHERE user_id = ? ORDER BY created_at", userId);
    }

    @Override
    public void save(Booking b) {
        update("INSERT INTO bookings (id, user_id, slot_id, created_at, state) VALUES (?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE state = VALUES(state)",
                b.getId(), b.getUserId(), b.getSlotId(), b.getCreatedAt(), b.getState().name());
    }
}
