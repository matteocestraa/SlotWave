package it.uniroma2.ispw.slotwave.dao.memory;

import it.uniroma2.ispw.slotwave.dao.UnassignedSlotLogDAO;
import it.uniroma2.ispw.slotwave.model.UnassignedSlotLog;

import java.util.List;

public class InMemoryUnassignedSlotLogDAO implements UnassignedSlotLogDAO {
    private final InMemoryStore<UnassignedSlotLog> store;

    public InMemoryUnassignedSlotLogDAO(InMemoryStore<UnassignedSlotLog> store) {
        this.store = store;
    }

    @Override
    public List<UnassignedSlotLog> findByTenant(String tenantId) {
        return store.findWhere(l -> l.getTenantId().equals(tenantId), UnassignedSlotLog::getLoggedAt);
    }

    @Override
    public void save(UnassignedSlotLog log) {
        store.save(log);
    }
}
