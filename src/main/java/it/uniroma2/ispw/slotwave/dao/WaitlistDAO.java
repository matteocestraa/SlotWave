package it.uniroma2.ispw.slotwave.dao;

import it.uniroma2.ispw.slotwave.model.WaitlistEntry;
import it.uniroma2.ispw.slotwave.model.WaitlistState;

import java.util.List;
import java.util.Optional;

public interface WaitlistDAO {
    Optional<WaitlistEntry> findById(String id);

    List<WaitlistEntry> findBySlot(String slotId);

    List<WaitlistEntry> findByUser(String userId);

    List<WaitlistEntry> findByState(WaitlistState state);

    void save(WaitlistEntry entry);
}
