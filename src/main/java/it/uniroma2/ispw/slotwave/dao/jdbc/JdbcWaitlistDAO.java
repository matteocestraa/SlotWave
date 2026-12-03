package it.uniroma2.ispw.slotwave.dao.jdbc;

import it.uniroma2.ispw.slotwave.dao.WaitlistDAO;
import it.uniroma2.ispw.slotwave.model.WaitlistEntry;
import it.uniroma2.ispw.slotwave.model.WaitlistState;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JdbcWaitlistDAO extends AbstractJdbcDAO<WaitlistEntry> implements WaitlistDAO {
    private static final String COLUMNS =
            "SELECT id, user_id, slot_id, joined_at, state, offered_slot_id, offer_expires_at FROM waitlist_entries";
    private static final String ORDER = " ORDER BY joined_at";

    public JdbcWaitlistDAO(JdbcConnectionProvider provider) {
        super(provider);
    }

    @Override
    protected RowMapper<WaitlistEntry> mapper() {
        return rs -> new WaitlistEntry(rs.getString("id"), rs.getString("user_id"), rs.getString("slot_id"),
                rs.getObject("joined_at", LocalDateTime.class), WaitlistState.valueOf(rs.getString("state")),
                rs.getString("offered_slot_id"), rs.getObject("offer_expires_at", LocalDateTime.class));
    }

    @Override
    public Optional<WaitlistEntry> findById(String id) {
        return queryOne(COLUMNS + " WHERE id = ?", id);
    }

    @Override
    public List<WaitlistEntry> findBySlot(String slotId) {
        return query(COLUMNS + " WHERE slot_id = ?" + ORDER, slotId);
    }

    @Override
    public List<WaitlistEntry> findByUser(String userId) {
        return query(COLUMNS + " WHERE user_id = ?" + ORDER, userId);
    }

    @Override
    public List<WaitlistEntry> findByState(WaitlistState state) {
        return query(COLUMNS + " WHERE state = ?" + ORDER, state.name());
    }

    @Override
    public void save(WaitlistEntry e) {
        update("INSERT INTO waitlist_entries (id, user_id, slot_id, joined_at, state, offered_slot_id, offer_expires_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE state = VALUES(state), "
                        + "offered_slot_id = VALUES(offered_slot_id), offer_expires_at = VALUES(offer_expires_at)",
                e.getId(), e.getUserId(), e.getSlotId(), e.getJoinedAt(), e.getState().name(), e.getOfferedSlotId(),
                e.getOfferExpiresAt());
    }
}
