package it.uniroma2.ispw.slotwave.dao.jdbc;

import it.uniroma2.ispw.slotwave.dao.SlotDAO;
import it.uniroma2.ispw.slotwave.model.Slot;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JdbcSlotDAO extends AbstractJdbcDAO<Slot> implements SlotDAO {
    private static final String COLUMNS = "SELECT id, resource_id, start_time, end_time, capacity FROM slots";

    public JdbcSlotDAO(JdbcConnectionProvider provider) {
        super(provider);
    }

    @Override
    protected RowMapper<Slot> mapper() {
        return rs -> new Slot(rs.getString("id"), rs.getString("resource_id"), rs.getObject("start_time", LocalDateTime.class),
                rs.getObject("end_time", LocalDateTime.class), rs.getInt("capacity"));
    }

    @Override
    public Optional<Slot> findById(String id) {
        return queryOne(COLUMNS + " WHERE id = ?", id);
    }

    @Override
    public List<Slot> findByResource(String resourceId) {
        return query(COLUMNS + " WHERE resource_id = ? ORDER BY start_time", resourceId);
    }

    @Override
    public void save(Slot s) {
        update("INSERT INTO slots (id, resource_id, start_time, end_time, capacity) VALUES (?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE capacity = VALUES(capacity)",
                s.getId(), s.getResourceId(), s.getStart(), s.getEnd(), s.getCapacity());
    }
}
