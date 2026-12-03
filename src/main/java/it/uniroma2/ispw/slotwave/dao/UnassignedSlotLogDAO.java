package it.uniroma2.ispw.slotwave.dao;

import it.uniroma2.ispw.slotwave.model.UnassignedSlotLog;

import java.util.List;

public interface UnassignedSlotLogDAO {
    List<UnassignedSlotLog> findByTenant(String tenantId);

    void save(UnassignedSlotLog log);
}
