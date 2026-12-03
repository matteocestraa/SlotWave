package it.uniroma2.ispw.slotwave.dao.jdbc;

import it.uniroma2.ispw.slotwave.dao.UnassignedSlotLogDAO;
import it.uniroma2.ispw.slotwave.model.UnassignedSlotLog;

import java.time.LocalDateTime;
import java.util.List;

public class JdbcUnassignedSlotLogDAO extends AbstractJdbcDAO<UnassignedSlotLog> implements UnassignedSlotLogDAO {
    public JdbcUnassignedSlotLogDAO(JdbcConnectionProvider provider) {
        super(provider);
    }

    @Override
    protected RowMapper<UnassignedSlotLog> mapper() {
        return rs -> new UnassignedSlotLog(rs.getString("id"), rs.getString("tenant_id"), rs.getString("slot_id"),
                rs.getObject("logged_at", LocalDateTime.class), rs.getString("reason"));
    }

    @Override
    public List<UnassignedSlotLog> findByTenant(String tenantId) {
        return query("SELECT id, tenant_id, slot_id, logged_at, reason FROM unassigned_slot_logs WHERE tenant_id = ? ORDER BY logged_at",
                tenantId);
    }

    @Override
    public void save(UnassignedSlotLog l) {
        update("INSERT INTO unassigned_slot_logs (id, tenant_id, slot_id, logged_at, reason) VALUES (?, ?, ?, ?, ?)",
                l.getId(), l.getTenantId(), l.getSlotId(), l.getLoggedAt(), l.getReason());
    }
}
